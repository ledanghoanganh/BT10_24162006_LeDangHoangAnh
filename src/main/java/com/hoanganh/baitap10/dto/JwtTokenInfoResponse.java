package com.hoanganh.baitap10.dto;

import java.time.LocalDateTime;

import com.hoanganh.baitap10.entity.UserToken;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JwtTokenInfoResponse {
    private Long id;
    private String jti;
    private String tokenType;
    private String familyId;
    private LocalDateTime issuedAt;
    private LocalDateTime expiresAt;
    private boolean revoked;
    private LocalDateTime revokedAt;
    private String revokeReason;
    private boolean expired;
    private boolean active;
    private boolean currentSession;

    public static JwtTokenInfoResponse fromEntity(UserToken entity, String currentAccessJti) {
        boolean isExpired = entity.getExpiresAt() != null && entity.getExpiresAt().isBefore(LocalDateTime.now());
        boolean isActive = !entity.isRevoked() && !isExpired;
        boolean isCurrent = currentAccessJti != null && currentAccessJti.equals(entity.getJti());

        return JwtTokenInfoResponse.builder()
                .id(entity.getId())
                .jti(entity.getJti())
                .tokenType(entity.getTokenType())
                .familyId(entity.getFamilyId())
                .issuedAt(entity.getIssuedAt())
                .expiresAt(entity.getExpiresAt())
                .revoked(entity.isRevoked())
                .revokedAt(entity.getRevokedAt())
                .revokeReason(entity.getRevokeReason())
                .expired(isExpired)
                .active(isActive)
                .currentSession(isCurrent)
                .build();
    }
}
