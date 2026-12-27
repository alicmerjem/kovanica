package com.kovanica.backend.exchange;

import com.kovanica.backend.account.Currency;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Generated;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "exchange_rates")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "base_currency", nullable = false, length = 3)
    private Currency baseCurrency;

    @Enumerated(EnumType.STRING)
    @Column(name = "quote_currency", nullable = false, length = 3)
    private Currency quoteCurrency;

    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal rate;

    @Column(name = "fetched_at", nullable = false)
    private Instant fetchedAt;

    public ExchangeRate(Currency baseCurrency, Currency quoteCurrency, BigDecimal rate, Instant fetchedAt) {
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
        this.rate = rate;
        this.fetchedAt = fetchedAt;
    }

    public void refresh(BigDecimal newRate, Instant now) {
        this.rate = newRate;
        this.fetchedAt = now;
    }

    public boolean isStale(Duration maxAge, Instant now) {
        return fetchedAt.plus(maxAge).isBefore(now);
    }
}
