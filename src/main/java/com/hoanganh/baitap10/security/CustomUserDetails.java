package com.hoanganh.baitap10.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.hoanganh.baitap10.entity.User;

import lombok.Getter;

@Getter
public class CustomUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final Integer id;
    private final String username;
    private final String email;
    private final String password;
    private final String fullName;
    private final String images;
    private final String role;
    private final boolean enabled;

    public CustomUserDetails(
            Integer id,
            String username,
            String email,
            String password,
            String fullName,
            String images,
            String role,
            boolean enabled) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.images = images;
        this.role = role;
        this.enabled = enabled;
    }

    public static CustomUserDetails fromUser(User u) {
        String rawRole;
        if (u.getRole() != null && u.getRole().getName() != null && !u.getRole().getName().isBlank()) {
            rawRole = u.getRole().getName().trim();
        } else if (u.getRoleid() == 1) {
            rawRole = "ROLE_ADMIN";
        } else if (u.getRoleid() == 2) {
            rawRole = "ROLE_MANAGER";
        } else {
            rawRole = "ROLE_USER";
        }
        String normalizedRole = rawRole.startsWith("ROLE_") ? rawRole : "ROLE_" + rawRole;
        String displayName = (u.getFullname() != null && !u.getFullname().isBlank())
                ? u.getFullname()
                : u.getUsername();

        return new CustomUserDetails(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getPassword(),
                displayName,
                u.getAvatar(),
                normalizedRole,
                u.isEnabled());
    }

    public String getDisplayAvatar() {
        if (images == null || images.isBlank()) {
            return "/images/avatar-placeholder.svg";
        }
        if (images.startsWith("http") || images.startsWith("/")) {
            return images;
        }
        return "/image?fname=" + images;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
