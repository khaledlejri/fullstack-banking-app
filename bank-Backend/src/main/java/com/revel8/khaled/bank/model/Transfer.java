package com.revel8.khaled.bank.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Transfer(UUID transferId,
                       UUID fromAccountId,
                       UUID toAccountId,
                       BigDecimal amount,
                       Instant timestamp) {
    public Transfer(UUID transferId, UUID fromAccountId, UUID toAccountId, BigDecimal amount) {
        this(transferId, fromAccountId, toAccountId, amount, Instant.now());
    }
}
