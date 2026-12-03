package com.ingescompany.doofplus.platform.iam.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * US06, scenario 2, through the API and the database of the dev profile: the sixth sign-in after five wrong
 * passwords answers 401 account-locked even with the right password. The transaction is rolled back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class SignInLockoutIntegrationTest {

    private static final String PASSWORD = "Lockout#2026qa";

    @Autowired
    private MockMvc mockMvc;

    private String signIn(String email, String password) {
        return """
                {"email": "%s", "password": "%s"}""".formatted(email, password);
    }

    @Test
    void fiveWrongPasswordsLockTheAccountForFifteenMinutes() throws Exception {
        var suffix = ThreadLocalRandom.current().nextInt(100_000, 999_999);
        var email = "lockout-" + suffix + "@example.com";
        mockMvc.perform(post("/api/v1/authentication/sign-up").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "%s", "password": "%s", "fullName": "Lockout Test", "environment": "administration",
                         "facility": "Lima", "organizationId": %d, "organizationName": "Lockout Lab", "plant": "Lima"}"""
                        .formatted(email, PASSWORD, 900_000_000L + suffix)))
                .andExpect(status().isCreated());

        for (int attempt = 1; attempt <= 4; attempt++) {
            mockMvc.perform(post("/api/v1/authentication/sign-in").contentType(MediaType.APPLICATION_JSON)
                            .content(signIn(email, "Wrong#2026qa")))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.details").value("invalid-credentials"));
        }
        mockMvc.perform(post("/api/v1/authentication/sign-in").contentType(MediaType.APPLICATION_JSON)
                        .content(signIn(email, "Wrong#2026qa")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.details").value("account-locked"));
        mockMvc.perform(post("/api/v1/authentication/sign-in").contentType(MediaType.APPLICATION_JSON)
                        .content(signIn(email, PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.details").value("account-locked"));
    }
}
