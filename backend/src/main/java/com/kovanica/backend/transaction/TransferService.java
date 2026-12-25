package com.kovanica.backend.transaction;

import com.kovanica.backend.account.Account;
import com.kovanica.backend.account.AccountNotFoundException;
import com.kovanica.backend.account.AccountRepository;
import com.kovanica.backend.transaction.dto.DepositRequest;
import com.kovanica.backend.transaction.dto.TransactionResponse;
import com.kovanica.backend.transaction.dto.TransferRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransferService(AccountRepository accountRepository,
                           TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResponse deposit(Long userId, Long accountId, DepositRequest request) {
        Account account = lockOwnedAccount(userId, accountId);

        account.credit(request.amount());
        Transaction deposit = Transaction.deposit(account, request.amount(), "Deposit");

        return TransactionResponse.from(transactionRepository.save(deposit));
    }

    @Transactional
    public TransactionResponse transfer(Long userId, String idempotencyKey, TransferRequest request) {
        Optional<Transaction> existing = transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return TransactionResponse.from(existing.get());
        }

        Long fromId = request.fromAccountId();
        Long toId = accountRepository.findIdByAccountNumber(request.toAccountNumber())
                .orElseThrow(() -> new TransferRejectedException("No account with that number"));

        if (fromId.equals(toId)) {
            throw new TransferRejectedException("You can't transfer to the same account");
        }

        // Always lock the lower id first, so two opposite transfers can't deadlock
        Account first = lock(Math.min(fromId, toId));
        Account second = lock(Math.max(fromId, toId));
        Account from = first.getId().equals(fromId) ? first : second;
        Account to = from == first ? second : first;

        if (!from.getOwner().getId().equals(userId)) {
            throw new AccountNotFoundException(fromId);
        }
        if (from.getCurrency() != to.getCurrency()) {
            throw new TransferRejectedException("Both accounts must use the same currency");
        }

        from.debit(request.amount());
        to.credit(request.amount());

        Transaction transfer = Transaction.transfer(
                from, to, request.amount(), request.description(), idempotencyKey);

        return TransactionResponse.from(transactionRepository.save(transfer));
    }

    private Account lockOwnedAccount(Long userId, Long accountId) {
        Account account = lock(accountId);
        if (!account.getOwner().getId().equals(userId)) {
            throw new AccountNotFoundException(accountId);
        }
        return account;
    }

    private Account lock(Long accountId) {
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
