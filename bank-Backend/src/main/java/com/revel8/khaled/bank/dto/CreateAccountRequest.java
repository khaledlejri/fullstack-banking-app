package com.revel8.khaled.bank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank String accountName,
        @PositiveOrZero BigDecimal initialBalance
) {}
