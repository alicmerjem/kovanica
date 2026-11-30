package com.kovanica.backend.auth;

public class EmailAlreadyTakenException extends RuntimeException {
    public EmailAlreadyTakenException(String email) {
        super("Email is already registered: " + email);
    }
}
