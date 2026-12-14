package com.hoanganh.baitap10.service;

import java.text.ParseException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.hoanganh.baitap10.exception.JwtExpiredException;
import com.hoanganh.baitap10.exception.JwtMalformedException;
import com.hoanganh.baitap10.exception.JwtSignatureException;
import com.hoanganh.baitap10.security.CustomUserDetails;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

@Service
public class JwtService {

    @Value("${security.jwt.secret-key}")
    private String secretKey;

    @Value("${security.jwt.expiration-time}")
    private long jwtExpiration;

    public String extractUsername(String token) {
        return extractClaim(token, JWTClaimsSet::getSubject);
    }

    public <T> T extractClaim(String token, Function<JWTClaimsSet, T> claimsResolver) {
        final JWTClaimsSet claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> extraClaims = new HashMap<>();
        if (userDetails instanceof CustomUserDetails cud) {
            extraClaims.put("uid", cud.getId());
            if (cud.getEmail() != null) {
                extraClaims.put("email", cud.getEmail());
            }
            if (cud.getFullName() != null) {
                extraClaims.put("fullName", cud.getFullName());
            }
            if (cud.getRole() != null) {
                extraClaims.put("role", cud.getRole());
            }
        }
        return generateToken(extraClaims, userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    public long getExpirationTime() {
        return jwtExpiration;
    }

    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
        long now = System.currentTimeMillis();

        JWTClaimsSet.Builder claimsBuilder = new JWTClaimsSet.Builder();
        if (extraClaims != null) {
            extraClaims.forEach(claimsBuilder::claim);
        }
        JWTClaimsSet claimsSet = claimsBuilder
                .subject(userDetails.getUsername())
                .issueTime(new Date(now))
                .expirationTime(new Date(now + expiration))
                .build();

        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.HS256)
                .type(JOSEObjectType.JWT)
                .build();

        try {
            SignedJWT signedJWT = new SignedJWT(header, claimsSet);
            signedJWT.sign(new MACSigner(getSignInKey()));
            return signedJWT.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Failed to sign JWT token", e);
        }
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username != null && username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        Date expiration = extractExpiration(token);
        return expiration != null && expiration.before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, JWTClaimsSet::getExpirationTime);
    }

    private JWTClaimsSet extractAllClaims(String token) {
        SignedJWT signedJWT;
        try {
            signedJWT = SignedJWT.parse(token);
        } catch (ParseException e) {
            throw new JwtMalformedException("Invalid JWT token format", e);
        }

        if (!JWSAlgorithm.HS256.equals(signedJWT.getHeader().getAlgorithm())) {
            throw new JwtSignatureException("Unsupported JWT algorithm");
        }

        try {
            if (!signedJWT.verify(new MACVerifier(getSignInKey()))) {
                throw new JwtSignatureException("The JWT signature is invalid");
            }
        } catch (JOSEException e) {
            throw new JwtSignatureException("Error verifying JWT signature", e);
        }

        JWTClaimsSet claims;
        try {
            claims = signedJWT.getJWTClaimsSet();
        } catch (ParseException e) {
            throw new JwtMalformedException("Invalid JWT claims", e);
        }

        if (claims.getExpirationTime() != null && claims.getExpirationTime().before(new Date())) {
            throw new JwtExpiredException("The JWT token has expired");
        }

        return claims;
    }

    private byte[] getSignInKey() {
        return Base64.getDecoder().decode(secretKey);
    }
}
