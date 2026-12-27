package com.kovanica.backend.transaction;

import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public class TransactionSpecifications {
    private TransactionSpecifications() {}

    public static Specification<Transaction> involvesAccount(Long accountId) {
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("fromAccount").get("id"), accountId),
                cb.equal(root.get("toAccount").get("id"), accountId)
        );
    }

    public static Specification<Transaction> hasType(TransactionType type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<Transaction> createdAtOrAfter(Instant from) {
        return (root, query, cb) -> from == null ? null : cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<Transaction> createdBefore(Instant to) {
        return (root, query, cb) -> to == null ? null : cb.lessThan(root.get("createdAt"), to);
    }
}
