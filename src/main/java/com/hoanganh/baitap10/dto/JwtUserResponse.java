package com.hoanganh.baitap10.dto;

import java.util.Date;

import com.hoanganh.baitap10.entity.User;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JwtUserResponse {
    private Integer id;
    private String username;
    private String fullName;
    private String email;
    private String images;
    private String phone;
    private String role;
    private boolean enabled;
    private Date createdAt;

    public static JwtUserResponse fromUser(User u) {
        String roleName;
        if (u.getRole() != null && u.getRole().getName() != null && !u.getRole().getName().isBlank()) {
            roleName = u.getRole().getName().trim();
        } else if (u.getRoleid() == 1) {
            roleName = "ROLE_ADMIN";
        } else if (u.getRoleid() == 2) {
            roleName = "ROLE_MANAGER";
        } else {
            roleName = "ROLE_USER";
        }

        return JwtUserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .fullName(u.getFullname() != null && !u.getFullname().isBlank() ? u.getFullname() : u.getUsername())
                .email(u.getEmail())
                .images(u.getAvatar())
                .phone(u.getPhone())
                .role(roleName)
                .enabled(u.isEnabled())
                .createdAt(u.getCreateddate())
                .build();
    }
}
