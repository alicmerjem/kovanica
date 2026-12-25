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
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}
