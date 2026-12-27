package com.kovanica.backend.exchange;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static com.kovanica.backend.account.Currency.BAM;
import static com.kovanica.backend.account.Currency.EUR;
import static com.kovanica.backend.account.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

    static final Instant NOW = Instant.parse("2026-12-27T12:00:00Z");

    @Mock
    ExchangeRateProvider provider;

    @Mock
    ExchangeRateRepository repository;

    ExchangeRateService service;

    @BeforeEach
    void setUp() {
        ExchangeProperties properties = new ExchangeProperties("http://unused", Duration.ofHours(24));
        Clock frozenClock = Clock.fixed(NOW, ZoneOffset.UTC);
        service = new ExchangeRateService(provider, repository, properties, frozenClock);
    }

    @Test
    void sameCurrency_rateIsOne() {
        assertThat(service.getRate(BAM, BAM)).isEqualByComparingTo("1");
        verifyNoInteractions(provider, repository);
    }

    @Test
    void bamToEur_usesThePegWithoutCallingTheApi() {
        assertThat(service.getRate(BAM, EUR)).isEqualByComparingTo("0.51129188");
        assertThat(service.getRate(EUR, BAM)).isEqualByComparingTo("1.95583");
        verifyNoInteractions(provider, repository);
    }

    @Test
    void eurToUsd_usesFreshCacheWithoutCallingTheApi() {
        cachedEurUsd("1.17", NOW.minus(Duration.ofHours(2)));

        assertThat(service.getRate(EUR, USD)).isEqualByComparingTo("1.17");
        verifyNoInteractions(provider);
    }

    @Test
    void staleCache_isRefreshedFromTheApi() {
        ExchangeRate stale = cachedEurUsd("1.10", NOW.minus(Duration.ofHours(30)));
        when(provider.fetchRate(EUR, USD)).thenReturn(new BigDecimal("1.17"));

        assertThat(service.getRate(EUR, USD)).isEqualByComparingTo("1.17");
        assertThat(stale.getRate()).isEqualByComparingTo("1.17");
        assertThat(stale.getFetchedAt()).isEqualTo(NOW);
        verify(repository).save(stale);
    }

    @Test
    void apiDown_fallsBackToStaleCache() {
        cachedEurUsd("1.10", NOW.minus(Duration.ofHours(30)));
        when(provider.fetchRate(EUR, USD)).thenThrow(new ExchangeRateUnavailableException("down", null));

        assertThat(service.getRate(EUR, USD)).isEqualByComparingTo("1.10");
    }

    @Test
    void apiDown_withoutCache_throws() {
        when(repository.findByBaseCurrencyAndQuoteCurrency(EUR, USD)).thenReturn(Optional.empty());
        when(provider.fetchRate(EUR, USD)).thenThrow(new ExchangeRateUnavailableException("down", null));

        assertThatThrownBy(() -> service.getRate(EUR, USD))
                .isInstanceOf(ExchangeRateUnavailableException.class);
    }

    @Test
    void bamToUsd_goesThroughTheEuro() {
        cachedEurUsd("1.17", NOW.minus(Duration.ofHours(1)));

        BigDecimal expected = new BigDecimal("1.17").divide(new BigDecimal("1.95583"), 8, RoundingMode.HALF_EVEN);
        assertThat(service.getRate(BAM, USD)).isEqualByComparingTo(expected);
    }

    private ExchangeRate cachedEurUsd(String rate, Instant fetchedAt) {
        ExchangeRate cached = new ExchangeRate(EUR, USD, new BigDecimal(rate), fetchedAt);
        when(repository.findByBaseCurrencyAndQuoteCurrency(EUR, USD)).thenReturn(Optional.of(cached));
        return cached;
    }
}