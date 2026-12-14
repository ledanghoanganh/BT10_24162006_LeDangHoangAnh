package com.hoanganh.baitap10.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hoanganh.baitap10.dto.JwtLoginResponse;
import com.hoanganh.baitap10.dto.JwtTokenInfoResponse;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.entity.UserToken;
import com.hoanganh.baitap10.exception.JwtExpiredException;
import com.hoanganh.baitap10.exception.JwtMalformedException;
import com.hoanganh.baitap10.exception.JwtRevokedException;
import com.hoanganh.baitap10.repository.UserRepository;
import com.hoanganh.baitap10.repository.UserTokenRepository;
import com.hoanganh.baitap10.security.CustomUserDetails;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class TokenManagementService {

    private final UserTokenRepository userTokenRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public JwtLoginResponse issueTokenPair(User user) {
        return issueTokenPair(user, UUID.randomUUID().toString());
    }

    private JwtLoginResponse issueTokenPair(User user, String familyId) {
        CustomUserDetails userDetails = CustomUserDetails.fromUser(user);
        String accessJti = UUID.randomUUID().toString();
        String refreshJti = UUID.randomUUID().toString();

        String accessToken = jwtService.generateAccessToken(userDetails, accessJti);
        String refreshToken = jwtService.generateRefreshToken(userDetails, refreshJti);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime accessExpiresAt = now.plus(jwtService.getExpirationTime(), ChronoUnit.MILLIS);
        LocalDateTime refreshExpiresAt = now.plus(jwtService.getRefreshExpirationTime(), ChronoUnit.MILLIS);

        UserToken accessEntity = UserToken.builder()
                .jti(accessJti)
                .tokenHash(sha256Hex(accessToken))
                .tokenType(JwtService.TOKEN_TYPE_ACCESS)
                .familyId(familyId)
                .user(user)
                .issuedAt(now)
                .expiresAt(accessExpiresAt)
                .revoked(false)
                .build();

        UserToken refreshEntity = UserToken.builder()
                .jti(refreshJti)
                .tokenHash(sha256Hex(refreshToken))
                .tokenType(JwtService.TOKEN_TYPE_REFRESH)
                .familyId(familyId)
                .user(user)
                .issuedAt(now)
                .expiresAt(refreshExpiresAt)
                .revoked(false)
                .build();

        userTokenRepository.save(accessEntity);
        userTokenRepository.save(refreshEntity);

        return JwtLoginResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getExpirationTime())
                .refreshExpiresIn(jwtService.getRefreshExpirationTime())
                .tokenType("Bearer")
                .build();
    }

    @Transactional(readOnly = true)
    public boolean isAccessTokenActive(String rawAccessToken, String jti) {
        if (rawAccessToken == null || rawAccessToken.isBlank() || jti == null || jti.isBlank()) {
            return false;
        }
        String hash = sha256Hex(rawAccessToken);
        return userTokenRepository.findByJti(jti)
                .filter(t -> !t.isRevoked())
                .filter(t -> JwtService.TOKEN_TYPE_ACCESS.equalsIgnoreCase(t.getTokenType()))
                .filter(t -> hash.equals(t.getTokenHash()))
                .filter(t -> t.getExpiresAt() != null && t.getExpiresAt().isAfter(LocalDateTime.now()))
                .isPresent();
    }

    public JwtLoginResponse refreshTokens(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new JwtMalformedException("Refresh token must not be empty");
        }

        jwtService.extractUsername(rawRefreshToken);
        if (!jwtService.isRefreshToken(rawRefreshToken)) {
            throw new JwtMalformedException("Provided token is not a refresh token");
        }

        String jti = jwtService.extractJti(rawRefreshToken);
        String hash = sha256Hex(rawRefreshToken);

        UserToken stored = userTokenRepository.findByJti(jti)
                .filter(t -> hash.equals(t.getTokenHash()))
                .orElseThrow(() -> new JwtRevokedException("Refresh token is not recognized"));

        if (stored.isRevoked()) {
            // Reuse detection: revoke entire token family immediately
            revokeFamily(stored.getFamilyId(), "REUSE_DETECTED");
            throw new JwtRevokedException("Refresh token has already been revoked");
        }

        LocalDateTime now = LocalDateTime.now();
        if (stored.getExpiresAt() != null && stored.getExpiresAt().isBefore(now)) {
            stored.setRevoked(true);
            stored.setRevokedAt(now);
            stored.setRevokeReason("EXPIRED");
            userTokenRepository.save(stored);
            throw new JwtExpiredException("Refresh token has expired");
        }

        User user = userRepository.findByUsernameOrEmailWithRole(stored.getUser().getUsername())
                .orElseThrow(() -> new JwtRevokedException("Token owner no longer exists"));
        if (!user.isEnabled()) {
            revokeFamily(stored.getFamilyId(), "USER_DISABLED");
            throw new DisabledException("User account is disabled");
        }

        // Rotate: revoke old access + refresh tokens in this family, then issue new pair
        revokeFamily(stored.getFamilyId(), "REFRESH_ROTATED");
        return issueTokenPair(user, stored.getFamilyId());
    }

    public int revokeToken(String rawAccessToken, String rawRefreshToken, String reason) {
        int count = 0;
        String finalReason = (reason != null && !reason.isBlank()) ? reason : "REVOKED_BY_USER";

        if (rawAccessToken != null && !rawAccessToken.isBlank()) {
            count += revokeByRawToken(rawAccessToken.trim(), finalReason);
        }
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            count += revokeByRawToken(rawRefreshToken.trim(), finalReason);
        }
        return count;
    }

    private int revokeByRawToken(String rawToken, String reason) {
        return userTokenRepository.findByTokenHash(sha256Hex(rawToken))
                .map(t -> revokeFamily(t.getFamilyId(), reason))
                .orElse(0);
    }

    private int revokeFamily(String familyId, String reason) {
        List<UserToken> active = userTokenRepository.findByFamilyIdAndRevokedFalse(familyId);
        if (active.isEmpty()) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        for (UserToken t : active) {
            t.setRevoked(true);
            t.setRevokedAt(now);
            t.setRevokeReason(reason);
        }
        userTokenRepository.saveAll(active);
        return active.size();
    }

    public void revokeByIdForUser(Long tokenId, Integer userId) {
        UserToken token = userTokenRepository.findById(tokenId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy token #" + tokenId));
        if (token.getUser() == null || token.getUser().getId() != userId) {
            throw new AccessDeniedException("Bạn không có quyền thu hồi token này");
        }
        if (!token.isRevoked()) {
            token.setRevoked(true);
            token.setRevokedAt(LocalDateTime.now());
            token.setRevokeReason("REVOKED_BY_USER");
            userTokenRepository.save(token);
        }
    }

    public int revokeAllForUser(Integer userId, String reason) {
        List<UserToken> active = userTokenRepository.findByUserIdAndRevokedFalse(userId);
        if (active.isEmpty()) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        String finalReason = (reason != null && !reason.isBlank()) ? reason : "REVOKE_ALL";
        for (UserToken t : active) {
            t.setRevoked(true);
            t.setRevokedAt(now);
            t.setRevokeReason(finalReason);
        }
        userTokenRepository.saveAll(active);
        return active.size();
    }

    @Transactional(readOnly = true)
    public List<JwtTokenInfoResponse> listTokensForUser(Integer userId, String currentAccessJti) {
        return userTokenRepository.findByUserIdOrderByIssuedAtDesc(userId).stream()
                .map(t -> JwtTokenInfoResponse.fromEntity(t, currentAccessJti))
                .toList();
    }

    public static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
