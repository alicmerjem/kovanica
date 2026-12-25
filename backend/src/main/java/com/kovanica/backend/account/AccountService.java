package com.kovanica.backend.account;

import com.kovanica.backend.account.dto.AccountResponse;
import com.kovanica.backend.account.dto.OpenAccountRequest;
import com.kovanica.backend.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountNumberGenerator accountNumberGenerator;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository, AccountNumberGenerator accountNumberGenerator) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Transactional
    public AccountResponse open(Long userId, OpenAccountRequest request) {
        Account account = new Account();
        account.setOwner(userRepository.getReferenceById(userId));
        account.setCurrency(request.currency());
        account.setAccountNumber(accountNumberGenerator.generate());

        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> listForUser(Long userId) {
        return accountRepository.findAllByOwnerIdOrderByCreatedAtAsc(userId).stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getForUser(Long userId, Long accountId) {
        return accountRepository.findByIdAndOwnerId(accountId, userId)
                .map(AccountResponse::from)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
