package com.hoanganh.baitap10;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
class JwtApiSecurityTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void jwtSignupLoginRefreshRevokeAndProtectedEndpointsWorkWithNimbus() throws Exception {
        String signupBody = """
                {
                  "email": "jwt_student@hcmute.edu.vn",
                  "password": "Password123",
                  "fullName": "Sinh Vien JWT"
                }
                """;

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signupBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("jwt_student@hcmute.edu.vn"))
                .andExpect(jsonPath("$.enabled").value(true));

        String loginBody = """
                {
                  "email": "user01@gmail.com",
                  "password": "123456"
                }
                """;

        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.refreshToken", notNullValue()))
                .andExpect(jsonPath("$.expiresIn").value(3600000))
                .andExpect(jsonPath("$.refreshExpiresIn").value(604800000))
                .andReturn();

        String json = loginResult.getResponse().getContentAsString();
        String accessToken = extractJsonField(json, "token");
        String refreshToken = extractJsonField(json, "refreshToken");

        // Unauthenticated
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());

        // Refresh token cannot be used as Bearer access token
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + refreshToken))
                .andExpect(status().isUnauthorized());

        // Valid access token works
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user01@gmail.com"));

        mockMvc.perform(get("/users/")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));

        // List tokens in DB
        mockMvc.perform(get("/users/tokens")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        // Malformed token -> 401
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer dfdfdfdfd"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.description").value("The JWT token is invalid"));

        // Refresh token rotation
        MvcResult refreshResult = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.refreshToken", notNullValue()))
                .andReturn();

        String refreshedJson = refreshResult.getResponse().getContentAsString();
        String newAccessToken = extractJsonField(refreshedJson, "token");
        String newRefreshToken = extractJsonField(refreshedJson, "refreshToken");

        // Old access token was revoked on rotation
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.description").value("The JWT token has been revoked"));

        // New access token works
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + newAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user01@gmail.com"));

        // Reusing already-rotated refresh token triggers reuse detection -> revokes family
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.description").value("The JWT token has been revoked"));

        // Family revoked -> newAccessToken is also revoked
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + newAccessToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.description").value("The JWT token has been revoked"));

        // Login again and revoke explicitly via /auth/revoke
        MvcResult loginAgain = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn();
        String token2 = extractJsonField(loginAgain.getResponse().getContentAsString(), "token");

        mockMvc.perform(post("/auth/revoke")
                        .header("Authorization", "Bearer " + token2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revokedCount", greaterThanOrEqualTo(2)));

        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + token2))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.description").value("The JWT token has been revoked"));

        // Sanity check unused variable
        if (newRefreshToken.isEmpty()) {
            throw new AssertionError("Empty refresh token");
        }
    }

    @Test
    void jwtPortalPagesRenderOk() throws Exception {
        mockMvc.perform(get("/jwt-login"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/user/profile"))
                .andExpect(status().isOk());
    }

    private String extractJsonField(String json, String field) {
        Matcher m = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        if (!m.find()) {
            throw new AssertionError("Missing field '" + field + "' in response: " + json);
        }
        return m.group(1);
    }
}
