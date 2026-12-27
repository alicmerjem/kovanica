package com.kovanica.backend.transaction;
import com.kovanica.backend.account.Account;
import com.kovanica.backend.account.Currency;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Immutable
@Table(name = "transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_account_id", nullable = false)
    private Account toAccount;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(length = 140)
    private String description;

    @Column(name = "converted_amount", precision = 19, scale = 4)
    private BigDecimal convertedAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "converted_currency", length = 3)
    private Currency convertedCurrency;

    @Column(name = "exchange_rate", precision = 19, scale = 8)
    private BigDecimal exchangeRate;

    @Column(name = "idempotency_key", unique = true, length = 64)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public static Transaction deposit(Account to, BigDecimal amount, String description) {
        Transaction transaction = new Transaction();
        transaction.type = TransactionType.DEPOSIT;
        transaction.toAccount = to;
        transaction.amount = amount;
        transaction.currency = to.getCurrency();
        transaction.description = description;
        return transaction;
    }

    public static Transaction transfer(Account from, Account to, BigDecimal amount,
                                       BigDecimal convertedAmount, BigDecimal exchangeRate,
                                       String description, String idempotencyKey) {
        Transaction transaction = new Transaction();
        transaction.type = TransactionType.TRANSFER;
        transaction.fromAccount = from;
        transaction.toAccount = to;
        transaction.amount = amount;
        transaction.currency = from.getCurrency();
        transaction.description = description;
        transaction.idempotencyKey = idempotencyKey;

        if (from.getCurrency() != to.getCurrency()) {
            transaction.convertedAmount = convertedAmount;
            transaction.convertedCurrency = to.getCurrency();
            transaction.exchangeRate = exchangeRate;
        }
        return transaction;
    }
}