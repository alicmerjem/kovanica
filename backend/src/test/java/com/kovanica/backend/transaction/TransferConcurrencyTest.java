package com.kovanica.backend.transaction;

import com.kovanica.backend.TestcontainersConfiguration;
import com.kovanica.backend.account.Account;
import com.kovanica.backend.account.AccountNumberGenerator;
import com.kovanica.backend.account.AccountRepository;
import com.kovanica.backend.account.Currency;
import com.kovanica.backend.account.InsufficientFundsException;
import com.kovanica.backend.transaction.dto.DepositRequest;
import com.kovanica.backend.transaction.dto.TransferRequest;
import com.kovanica.backend.user.User;
import com.kovanica.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TransferConcurrencyTest {

    @Autowired
    TransferService transferService;

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    AccountNumberGenerator accountNumberGenerator;

    @Test
    void concurrentTransfersNeverOverdrawTheAccount() throws Exception {
        User user = userRepository.save(newUser());
        Account from = accountRepository.save(newAccount(user));
        Account to = accountRepository.save(newAccount(user));
        transferService.deposit(user.getId(), from.getId(), new DepositRequest(new BigDecimal("100.00")));

        int attempts = 50;
        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch startSignal = new CountDownLatch(1);
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        List<Future<?>> results = new ArrayList<>();

        for (int i = 0; i < attempts; i++) {
            String idempotencyKey = UUID.randomUUID().toString();
            results.add(pool.submit(() -> {
                startSignal.await();
                try {
                    transferService.transfer(user.getId(), idempotencyKey, new TransferRequest(
                            from.getId(), to.getAccountNumber(), new BigDecimal("10.00"), "Concurrency test"));
                    succeeded.incrementAndGet();
                } catch (InsufficientFundsException e) {
                    rejected.incrementAndGet();
                }
                return null;
            }));
        }

        startSignal.countDown();
        for (Future<?> result : results) {
            result.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertThat(succeeded.get()).isEqualTo(10);
        assertThat(rejected.get()).isEqualTo(40);
        assertThat(balanceOf(from)).isEqualByComparingTo("0");
        assertThat(balanceOf(to)).isEqualByComparingTo("100");
    }

    private BigDecimal balanceOf(Account account) {
        return accountRepository.findById(account.getId()).orElseThrow().getBalance();
    }

    private User newUser() {
        User user = new User();
        user.setEmail("concurrency-" + UUID.randomUUID() + "@kovanica.ba");
        user.setPasswordHash("not-used");
        user.setFirstName("Load");
        user.setLastName("Test");
        return user;
    }

    private Account newAccount(User owner) {
        Account account = new Account();
        account.setOwner(owner);
        account.setCurrency(Currency.BAM);
        account.setAccountNumber(accountNumberGenerator.generate());
        return account;
    }
}