package com.kovanica.backend.account;

public class AccountNotActiveException extends RuntimeException {
    public AccountNotActiveException(Long accountId) {
        super("Account: " + accountId + " is not active.");
    }
}
