package com.revel8.khaled.bank.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountDto(UUID accountId,
                         String accountName,
                         BigDecimal balance,
                         Instant createdAt) {}