package com.kovanica.backend.exchange;

import com.kovanica.backend.account.Currency;

import java.math.BigDecimal;

public interface ExchangeRateProvider {
    BigDecimal fetchRate(Currency base, Currency quote);
}
