package com.hoanganh.baitap10.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JwtLoginResponse {
    private String token;
    private String refreshToken;
    private long expiresIn;
    private long refreshExpiresIn;
    @Builder.Default
    private String tokenType = "Bearer";
}
