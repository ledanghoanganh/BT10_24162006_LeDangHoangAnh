package com.hoanganh.baitap10.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtRevokeRequest {
    private String token;
    private String refreshToken;
}
