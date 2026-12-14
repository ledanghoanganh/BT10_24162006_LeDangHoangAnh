package com.hoanganh.baitap10.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hoanganh.baitap10.dto.JwtTokenInfoResponse;
import com.hoanganh.baitap10.dto.JwtUserResponse;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.repository.UserRepository;
import com.hoanganh.baitap10.service.JwtService;
import com.hoanganh.baitap10.service.TokenManagementService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class JwtUserRestController {

    private final UserRepository userRepository;
    private final TokenManagementService tokenManagementService;
    private final JwtService jwtService;

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public ResponseEntity<JwtUserResponse> authenticatedUser() {
        User currentUser = resolveCurrentUser();
        return ResponseEntity.ok(JwtUserResponse.fromUser(currentUser));
    }

    @GetMapping({ "", "/" })
    @Transactional(readOnly = true)
    public ResponseEntity<List<JwtUserResponse>> allUsers() {
        List<JwtUserResponse> users = userRepository.findAll().stream()
                .map(JwtUserResponse::fromUser)
                .toList();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/tokens")
    @Transactional(readOnly = true)
    public ResponseEntity<List<JwtTokenInfoResponse>> myTokens(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        User currentUser = resolveCurrentUser();
        String currentJti = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                currentJti = jwtService.extractJti(authHeader.substring(7));
            } catch (Exception ignored) {
                currentJti = null;
            }
        }
        return ResponseEntity.ok(tokenManagementService.listTokensForUser(currentUser.getId(), currentJti));
    }

    @PostMapping("/tokens/{id}/revoke")
    public ResponseEntity<Map<String, Object>> revokeTokenById(@PathVariable("id") Long id) {
        User currentUser = resolveCurrentUser();
        tokenManagementService.revokeByIdForUser(id, currentUser.getId());
        return ResponseEntity.ok(Map.of("message", "Đã thu hồi token #" + id));
    }

    @PostMapping("/tokens/revoke-all")
    public ResponseEntity<Map<String, Object>> revokeAllMyTokens() {
        User currentUser = resolveCurrentUser();
        int count = tokenManagementService.revokeAllForUser(currentUser.getId(), "REVOKE_ALL");
        return ResponseEntity.ok(Map.of(
                "message", "Đã thu hồi toàn bộ token",
                "revokedCount", count));
    }

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsernameOrEmailWithRole(authentication.getName())
                .orElseThrow();
    }
}
