package com.kovanica.backend.account;

import com.jayway.jsonpath.JsonPath;
import com.kovanica.backend.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AccountIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void userCanOpenAndListOwnAccounts() throws Exception {
        String token = registerAndLogin();

        openAccount(token, "BAM")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value(startsWith("BA39999")))
                .andExpect(jsonPath("$.currency").value("BAM"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        openAccount(token, "EUR").andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/accounts").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].currency").value("BAM"))
                .andExpect(jsonPath("$[1].currency").value("EUR"));
    }

    @Test
    void userCannotSeeSomeoneElsesAccount() throws Exception {
        String ownerToken = registerAndLogin();
        String intruderToken = registerAndLogin();

        MvcResult result = openAccount(ownerToken, "BAM").andReturn();
        Integer accountId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/accounts/" + accountId).header("Authorization", "Bearer " + intruderToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/accounts/" + accountId).header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());
    }

    @Test
    void invalidCurrency_returns400() throws Exception {
        String token = registerAndLogin();

        openAccount(token, "GBP").andExpect(status().isBadRequest());
    }

    @Test
    void withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/accounts"))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions openAccount(String token, String currency) throws Exception {
        return mockMvc.perform(post("/api/v1/accounts")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "currency": "%s" }
                        """.formatted(currency)));
    }

    private String registerAndLogin() throws Exception {
        String email = "user-" + UUID.randomUUID() + "@kovanica.ba";

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "supersecret123",
                                  "firstName": "Test",
                                  "lastName": "User"
                                }
                                """.formatted(email)))
                .andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s", "password": "supersecret123" }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();

        return JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");
    }
}
