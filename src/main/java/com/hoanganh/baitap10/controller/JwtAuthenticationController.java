package com.hoanganh.baitap10.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hoanganh.baitap10.dto.JwtLoginRequest;
import com.hoanganh.baitap10.dto.JwtLoginResponse;
import com.hoanganh.baitap10.dto.JwtRefreshRequest;
import com.hoanganh.baitap10.dto.JwtRevokeRequest;
import com.hoanganh.baitap10.dto.JwtSignupRequest;
import com.hoanganh.baitap10.dto.JwtUserResponse;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.service.JwtAuthenticationService;
import com.hoanganh.baitap10.service.TokenManagementService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class JwtAuthenticationController {

    private final JwtAuthenticationService jwtAuthenticationService;
    private final TokenManagementService tokenManagementService;

    @PostMapping("/signup")
    @Transactional
    public ResponseEntity<JwtUserResponse> register(@RequestBody JwtSignupRequest registerUser) {
        User registeredUser = jwtAuthenticationService.signup(registerUser);
        return ResponseEntity.ok(JwtUserResponse.fromUser(registeredUser));
    }

    @PostMapping("/login")
    @Transactional
    public ResponseEntity<JwtLoginResponse> authenticate(@RequestBody JwtLoginRequest loginUser) {
        User authenticatedUser = jwtAuthenticationService.authenticate(loginUser);
        return ResponseEntity.ok(tokenManagementService.issueTokenPair(authenticatedUser));
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtLoginResponse> refresh(@RequestBody JwtRefreshRequest request) {
        String refreshToken = request != null ? request.getRefreshToken() : null;
        return ResponseEntity.ok(tokenManagementService.refreshTokens(refreshToken));
    }

    @PostMapping({ "/revoke", "/logout" })
    public ResponseEntity<Map<String, Object>> revoke(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) JwtRevokeRequest request) {
        String accessToken = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        } else if (request != null && request.getToken() != null) {
            accessToken = request.getToken();
        }
        String refreshToken = request != null ? request.getRefreshToken() : null;

        int revokedCount = tokenManagementService.revokeToken(accessToken, refreshToken, "REVOKED_BY_USER");
        return ResponseEntity.ok(Map.of(
                "message", "Token revoked successfully",
                "revokedCount", revokedCount));
    }
}
