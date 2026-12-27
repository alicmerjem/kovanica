package com.kovanica.backend.transaction;

import com.jayway.jsonpath.JsonPath;
import com.kovanica.backend.TestcontainersConfiguration;
import com.kovanica.backend.exchange.ExchangeRateProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.UUID;

import static com.kovanica.backend.account.Currency.EUR;
import static com.kovanica.backend.account.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CurrencyAndHistoryIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ExchangeRateProvider exchangeRateProvider;

    @Test
    void crossCurrencyTransfersConvertAndAppearInHistory() throws Exception {
        when(exchangeRateProvider.fetchRate(EUR, USD)).thenReturn(new BigDecimal("1.17"));

        String token = registerAndLogin();
        Long bam = openAccount(token, "BAM");
        String eurNumber = accountNumber(token, openAccount(token, "EUR"));
        Long usd = openAccount(token, "USD");
        String usdNumber = accountNumber(token, usd);

        deposit(token, bam, "1000.00").andExpect(status().isCreated());

        // BAM -> EUR uses the fixed peg, the API is never called
        transfer(token, bam, eurNumber, "100.00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.convertedCurrency").value("EUR"))
                .andExpect(jsonPath("$.convertedAmount").value(51.13))
                .andExpect(jsonPath("$.exchangeRate").value(0.51129188));

        // BAM -> USD goes through the euro, using the mocked EUR/USD rate
        transfer(token, bam, usdNumber, "100.00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.convertedCurrency").value("USD"))
                .andExpect(jsonPath("$.convertedAmount").value(59.82));

        assertThat(balanceOf(token, bam)).isEqualByComparingTo("800.00");
        assertThat(balanceOf(token, usd)).isEqualByComparingTo("59.82");

        // History: newest first, paginated, filterable
        mockMvc.perform(get("/api/v1/accounts/" + bam + "/transactions?size=2").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].convertedCurrency").value("USD"));

        mockMvc.perform(get("/api/v1/accounts/" + bam + "/transactions?type=DEPOSIT").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].type").value("DEPOSIT"));
    }

    @Test
    void historyOfSomeoneElsesAccount_returns404() throws Exception {
        String owner = registerAndLogin();
        String intruder = registerAndLogin();
        Long account = openAccount(owner, "BAM");

        mockMvc.perform(get("/api/v1/accounts/" + account + "/transactions").header("Authorization", bearer(intruder)))
                .andExpect(status().isNotFound());
    }

    private ResultActions transfer(String token, Long fromId, String toNumber, String amount) throws Exception {
        return mockMvc.perform(post("/api/v1/transfers")
                .header("Authorization", bearer(token))
                .header("Idempotency-Key", UUID.randomUUID().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "fromAccountId": %d, "toAccountNumber": "%s", "amount": %s }
                        """.formatted(fromId, toNumber, amount)));
    }

    private ResultActions deposit(String token, Long accountId, String amount) throws Exception {
        return mockMvc.perform(post("/api/v1/accounts/" + accountId + "/deposits")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "amount": %s }
                        """.formatted(amount)));
    }

    private Long openAccount(String token, String currency) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "currency": "%s" }
                                """.formatted(currency)))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private String accountNumber(String token, Long accountId) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/accounts/" + accountId).header("Authorization", bearer(token)))
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.accountNumber");
    }

    private BigDecimal balanceOf(String token, Long accountId) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/accounts/" + accountId).header("Authorization", bearer(token)))
                .andReturn();
        Object balance = JsonPath.read(result.getResponse().getContentAsString(), "$.balance");
        return new BigDecimal(balance.toString());
    }

    private String registerAndLogin() throws Exception {
        String email = "user-" + UUID.randomUUID() + "@kovanica.ba";
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s", "password": "supersecret123", "firstName": "Test", "lastName": "User" }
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

    private String bearer(String token) {
        return "Bearer " + token;
    }
}