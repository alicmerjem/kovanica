package com.kovanica.backend.exchange;

import com.kovanica.backend.account.Currency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {
    Optional<ExchangeRate> findByBaseCurrencyAndQuoteCurrency(Currency base, Currency quote);
}
