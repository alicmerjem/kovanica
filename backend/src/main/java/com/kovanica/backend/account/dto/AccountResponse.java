package com.kovanica.backend.account.dto;

import com.kovanica.backend.account.Account;
import com.kovanica.backend.account.AccountStatus;
import com.kovanica.backend.account.Currency;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(    Long id,
                                  String accountNumber,
                                  Currency currency,
                                  BigDecimal balance,
                                  AccountStatus status,
                                  Instant createdAt) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCurrency(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }
}
