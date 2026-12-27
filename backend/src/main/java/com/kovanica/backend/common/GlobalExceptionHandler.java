package com.kovanica.backend.common;

import com.kovanica.backend.account.AccountNotActiveException;
import com.kovanica.backend.account.AccountNotFoundException;
import com.kovanica.backend.account.InsufficientFundsException;
import com.kovanica.backend.auth.EmailAlreadyTakenException;
import com.kovanica.backend.auth.InvalidCredentialsException;
import com.kovanica.backend.exchange.ExchangeRateUnavailableException;
import com.kovanica.backend.transaction.TransferRejectedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyTakenException.class)
    ProblemDetail handleEmailTaken(EmailAlreadyTakenException ex) {
        return problem(HttpStatus.CONFLICT, "Email already registered", ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        return problem(HttpStatus.CONFLICT, "Conflict", "The request conflicts with existing data");
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ProblemDetail handleInvalidCredentials(InvalidCredentialsException ex) {
        return problem(HttpStatus.UNAUTHORIZED, "Invalid credentials", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Validation failed", "One or more fields are invalid");

        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler(AccountNotFoundException.class)
    ProblemDetail handleAccountNotFound(AccountNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Account not found", ex.getMessage());
    }

    @ExceptionHandler(InsufficientFundsException.class)
    ProblemDetail handleInsufficientFunds(InsufficientFundsException ex) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Insufficient funds", ex.getMessage());
    }

    @ExceptionHandler(AccountNotActiveException.class)
    ProblemDetail handleAccountNotActive(AccountNotActiveException ex) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Account not active", ex.getMessage());
    }

    @ExceptionHandler(TransferRejectedException.class)
    ProblemDetail handleTransferRejected(TransferRejectedException ex) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Transfer rejected", ex.getMessage());
    }

    @ExceptionHandler(ExchangeRateUnavailableException.class)
    ProblemDetail handleExchangeRateUnavailable(ExchangeRateUnavailableException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Exchange rate unavailable", "Currency conversion is temporarily unavailable. Try again later.");
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
