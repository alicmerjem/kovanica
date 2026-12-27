package com.kovanica.backend.exchange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.kovanica.backend.account.Currency;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.time.Duration;

@Component
public class FrankfurterExchangeRateProvider implements ExchangeRateProvider {

    private final RestClient restClient;

    public FrankfurterExchangeRateProvider(ExchangeProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public BigDecimal fetchRate(Currency base, Currency quote) {
        try {
            FrankfurterRate response = restClient.get()
                    .uri("/v2/rate/{base}/{quote}", base.name(), quote.name())
                    .retrieve()
                    .body(FrankfurterRate.class);

            if (response == null || response.rate() == null) {
                throw new ExchangeRateUnavailableException("Empty response for " + base + "/" + quote, null);
            }
            return response.rate();
        } catch (RestClientException e) {
            throw new ExchangeRateUnavailableException("Could not fetch " + base + "/" + quote, e);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record FrankfurterRate(BigDecimal rate) {
    }
}
