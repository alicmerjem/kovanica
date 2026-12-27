package com.kovanica.backend.exchange;

import com.kovanica.backend.account.Currency;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
public class ExchangeRateService {

    static final BigDecimal BAM_PER_EUR = new BigDecimal("1.95583");
    private static final int RATE_SCALE = 8;

    private final ExchangeRateProvider provider;
    private final ExchangeRateRepository repository;
    private final ExchangeProperties properties;
    private final Clock clock;

    public ExchangeRateService(ExchangeRateProvider provider,
                               ExchangeRateRepository repository,
                               ExchangeProperties properties,
                               Clock clock) {
        this.provider = provider;
        this.repository = repository;
        this.properties = properties;
        this.clock = clock;
    }

    public BigDecimal getRate(Currency from, Currency to) {
        if (from == to) {
            return BigDecimal.ONE;
        }
        return perEur(to).divide(perEur(from), RATE_SCALE, RoundingMode.HALF_EVEN);
    }

    private BigDecimal perEur(Currency currency) {
        return switch (currency) {
            case EUR -> BigDecimal.ONE;
            case BAM -> BAM_PER_EUR;
            case USD -> cachedRate(Currency.EUR, Currency.USD);
        };
    }

    private BigDecimal cachedRate(Currency base, Currency quote) {
        Instant now = clock.instant();
        Optional<ExchangeRate> cached = repository.findByBaseCurrencyAndQuoteCurrency(base, quote);

        if (cached.isPresent() && !cached.get().isStale(properties.maxAge(), now)) {
            return cached.get().getRate();
        }

        try {
            BigDecimal fresh = provider.fetchRate(base, quote);
            ExchangeRate rate = cached.orElseGet(() -> new ExchangeRate(base, quote, fresh, now));
            rate.refresh(fresh, now);
            repository.save(rate);
            return fresh;
        } catch (ExchangeRateUnavailableException e) {
            if (cached.isPresent()) {
                log.warn("Using stale {}/{} rate from {}", base, quote, cached.get().getFetchedAt(), e);
                return cached.get().getRate();
            }
            throw e;
        }
    }
}
