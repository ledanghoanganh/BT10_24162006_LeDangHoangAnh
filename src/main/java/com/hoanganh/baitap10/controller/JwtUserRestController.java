package com.hoanganh.baitap10.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hoanganh.baitap10.dto.JwtUserResponse;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class JwtUserRestController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public ResponseEntity<JwtUserResponse> authenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByUsernameOrEmailWithRole(authentication.getName())
                .orElseThrow();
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
}
