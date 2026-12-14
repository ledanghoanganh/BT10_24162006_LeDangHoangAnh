package com.hoanganh.baitap10.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Base64;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.hoanganh.baitap10.entity.Role;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.exception.JwtExpiredException;
import com.hoanganh.baitap10.exception.JwtMalformedException;
import com.hoanganh.baitap10.exception.JwtSignatureException;
import com.hoanganh.baitap10.security.CustomUserDetails;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

class JwtServiceTest {

    private static final String SECRET = "3cfa76ef14937c1c0ea519f8fc057a80fcd04a7420f8e8bcd0a7567c272e007b";

    private JwtService jwtService;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);
        ReflectionTestUtils.setField(jwtService, "jwtRefreshExpiration", 604800000L);

        User user = User.builder()
                .id(1)
                .username("user01")
                .email("user01@gmail.com")
                .fullname("Le Dang Hoang Anh")
                .password("x")
                .roleid(5)
                .role(new Role("ROLE_USER"))
                .status(1)
                .build();
        userDetails = CustomUserDetails.fromUser(user);
    }

    @Test
    void generateAndValidateTokenWithClaims() throws Exception {
        String token = jwtService.generateAccessToken(userDetails, "jti-access-01");

        assertEquals(3, token.split("\\.").length);
        SignedJWT parsed = SignedJWT.parse(token);
        assertEquals(JWSAlgorithm.HS256, parsed.getHeader().getAlgorithm());
        assertEquals(JOSEObjectType.JWT, parsed.getHeader().getType());
        assertEquals("jti-access-01", parsed.getJWTClaimsSet().getJWTID());
        assertEquals(JwtService.TOKEN_TYPE_ACCESS, parsed.getJWTClaimsSet().getStringClaim("token_type"));
        assertEquals("user01@gmail.com", parsed.getJWTClaimsSet().getStringClaim("email"));
        assertEquals("ROLE_USER", parsed.getJWTClaimsSet().getStringClaim("role"));

        assertEquals("user01", jwtService.extractUsername(token));
        assertEquals("jti-access-01", jwtService.extractJti(token));
        assertTrue(jwtService.isAccessToken(token));
        assertFalse(jwtService.isRefreshToken(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));

        String refresh = jwtService.generateRefreshToken(userDetails, "jti-refresh-01");
        assertTrue(jwtService.isRefreshToken(refresh));
        assertFalse(jwtService.isAccessToken(refresh));
        assertEquals("jti-refresh-01", jwtService.extractJti(refresh));
    }

    @Test
    void tamperedSignatureThrows() {
        String token = jwtService.generateToken(userDetails);
        String[] parts = token.split("\\.");
        char first = parts[2].charAt(0);
        String badSig = (first == 'A' ? 'B' : 'A') + parts[2].substring(1);
        String tampered = parts[0] + "." + parts[1] + "." + badSig;

        assertThrows(JwtSignatureException.class, () -> jwtService.extractUsername(tampered));
    }

    @Test
    void expiredTokenThrows() throws Exception {
        long now = System.currentTimeMillis();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(userDetails.getUsername())
                .issueTime(new Date(now - 7200000))
                .expirationTime(new Date(now - 3600000))
                .build();
        SignedJWT jwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.HS256).type(JOSEObjectType.JWT).build(),
                claims);
        jwt.sign(new MACSigner(Base64.getDecoder().decode(SECRET)));
        String token = jwt.serialize();

        assertThrows(JwtExpiredException.class, () -> jwtService.extractUsername(token));
    }

    @Test
    void malformedTokenThrows() {
        assertThrows(JwtMalformedException.class, () -> jwtService.extractUsername("dfdfdfdfd"));
    }

    @Test
    void tokenOfAnotherUserIsInvalid() {
        String token = jwtService.generateToken(userDetails);

        User other = User.builder()
                .id(2)
                .username("other")
                .email("other@hcmute.edu.vn")
                .password("x")
                .roleid(5)
                .status(1)
                .build();
        assertFalse(jwtService.isTokenValid(token, CustomUserDetails.fromUser(other)));
    }
}
