package com.kovanica.backend.account.dto;

import com.kovanica.backend.account.Currency;
import jakarta.validation.constraints.NotNull;

public record OpenAccountRequest(@NotNull Currency currency) {
}
