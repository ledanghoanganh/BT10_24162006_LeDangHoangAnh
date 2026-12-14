package com.hoanganh.baitap10.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtSignupRequest {
    private String username;
    private String email;
    private String password;
    private String fullName;
    private String images;
    private String phone;
}
