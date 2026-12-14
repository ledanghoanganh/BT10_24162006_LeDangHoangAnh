package com.hoanganh.baitap10.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtLoginRequest {
    private String email;
    private String username;
    private String password;

    public String resolveLoginIdentifier() {
        if (email != null && !email.isBlank()) {
            return email.trim();
        }
        return username != null ? username.trim() : "";
    }
}
