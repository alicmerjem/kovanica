package com.kovanica.backend.account;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class AccountNumberGenerator {

    private static final String PREFIX = "BA39999";
    private static final int RANDOM_DIGITS = 13;

    private final SecureRandom random = new SecureRandom();
    private final AccountRepository accountRepository;

    public AccountNumberGenerator(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public String generate() {
        String number;
        do {
            number = PREFIX + randomDigits();
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    private String randomDigits() {
        StringBuilder digits = new StringBuilder(RANDOM_DIGITS);
        for (int i = 0; i < RANDOM_DIGITS; i++) {
            digits.append(random.nextInt(10));
        }
        return digits.toString();
    }
}