package com.hoanganh.baitap10.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hoanganh.baitap10.dto.JwtLoginRequest;
import com.hoanganh.baitap10.dto.JwtLoginResponse;
import com.hoanganh.baitap10.dto.JwtSignupRequest;
import com.hoanganh.baitap10.dto.JwtUserResponse;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.security.CustomUserDetails;
import com.hoanganh.baitap10.service.JwtAuthenticationService;
import com.hoanganh.baitap10.service.JwtService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class JwtAuthenticationController {

    private final JwtService jwtService;
    private final JwtAuthenticationService jwtAuthenticationService;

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
        String jwtToken = jwtService.generateToken(CustomUserDetails.fromUser(authenticatedUser));

        JwtLoginResponse response = JwtLoginResponse.builder()
                .token(jwtToken)
                .expiresIn(jwtService.getExpirationTime())
                .build();

        return ResponseEntity.ok(response);
    }
}
