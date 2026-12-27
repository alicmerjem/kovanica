package com.kovanica.backend.transaction.dto;

import com.kovanica.backend.account.Currency;
import com.kovanica.backend.transaction.Transaction;
import com.kovanica.backend.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;


public record TransactionResponse(Long id,
                                  TransactionType type,
                                  Long fromAccountId,
                                  Long toAccountId,
                                  BigDecimal amount,
                                  Currency currency,
                                  BigDecimal convertedAmount,
                                  Currency convertedCurrency,
                                  BigDecimal exchangeRate,
                                  String description,
                                  Instant createdAt) {
    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getFromAccount() == null ? null : transaction.getFromAccount().getId(),
                transaction.getToAccount().getId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getConvertedAmount(),
                transaction.getConvertedCurrency(),
                transaction.getExchangeRate(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}
