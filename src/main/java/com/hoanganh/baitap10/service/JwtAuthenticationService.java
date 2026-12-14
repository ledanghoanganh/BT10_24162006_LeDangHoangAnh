package com.hoanganh.baitap10.service;

import java.util.Date;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hoanganh.baitap10.dto.JwtLoginRequest;
import com.hoanganh.baitap10.dto.JwtSignupRequest;
import com.hoanganh.baitap10.entity.Role;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.repository.RoleRepository;
import com.hoanganh.baitap10.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtAuthenticationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public User signup(JwtSignupRequest input) {
        String email = input.getEmail() != null ? input.getEmail().trim().toLowerCase() : "";
        String password = input.getPassword() != null ? input.getPassword() : "";

        if (email.isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống!");
        }
        if (password.isBlank()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống!");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email '" + email + "' đã được đăng ký!");
        }

        String username;
        if (input.getUsername() != null && !input.getUsername().isBlank()) {
            username = input.getUsername().trim();
            if (userRepository.existsByUsername(username)) {
                throw new IllegalArgumentException("Username '" + username + "' đã tồn tại!");
            }
        } else {
            username = deriveUniqueUsername(email);
        }

        Role userRole = roleRepository.findByNameIgnoreCase("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));

        String fullName = (input.getFullName() != null && !input.getFullName().isBlank())
                ? input.getFullName().trim()
                : username;
        String avatar = (input.getImages() != null && !input.getImages().isBlank())
                ? input.getImages().trim()
                : null;
        String phone = (input.getPhone() != null && !input.getPhone().isBlank())
                ? input.getPhone().trim()
                : "";

        User user = User.builder()
                .username(username)
                .email(email)
                .fullname(fullName)
                .password(passwordEncoder.encode(password))
                .avatar(avatar)
                .phone(phone)
                .roleid(5)
                .role(userRole)
                .status(1)
                .createddate(new Date())
                .build();

        return userRepository.save(user);
    }

    public User authenticate(JwtLoginRequest input) {
        String loginKey = input.resolveLoginIdentifier();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginKey, input.getPassword()));

        return userRepository.findByUsernameOrEmailWithRole(loginKey)
                .orElseThrow();
    }

    private String deriveUniqueUsername(String email) {
        String prefix = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
        String base = prefix.replaceAll("[^a-zA-Z0-9_.-]", "");
        if (base.isBlank()) {
            base = "user";
        }
        String candidate = base;
        int suffix = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = base + suffix++;
        }
        return candidate;
    }
}
