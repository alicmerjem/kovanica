package com.kovanica.backend.transaction;

import com.kovanica.backend.account.AccountNotFoundException;
import com.kovanica.backend.account.AccountRepository;
import com.kovanica.backend.common.PageResponse;
import com.kovanica.backend.transaction.dto.TransactionResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static com.kovanica.backend.transaction.TransactionSpecifications.*;

@Service
public class TransactionHistoryService {

    private static final int MAX_PAGE_SIZE = 100;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionHistoryService(AccountRepository accountRepository,
                                     TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> history(Long userId, Long accountId, TransactionType type,
                                                     LocalDate from, LocalDate to, int page, int size) {
        accountRepository.findByIdAndOwnerId(accountId, userId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        Specification<Transaction> filter = involvesAccount(accountId)
                .and(hasType(type))
                .and(createdAtOrAfter(startOfDay(from)))
                .and(createdBefore(to == null ? null : startOfDay(to.plusDays(1))));

        PageRequest pageRequest = PageRequest.of(
                Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));

        return PageResponse.from(transactionRepository.findAll(filter, pageRequest).map(TransactionResponse::from));
    }

    private static Instant startOfDay(LocalDate date) {
        return date == null ? null : date.atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
