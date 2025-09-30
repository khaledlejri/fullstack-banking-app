package com.revel8.khaled.bank.exception;

import java.math.BigDecimal;
import java.util.UUID;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(UUID accountId, BigDecimal attempted, BigDecimal balance) {
        super("Insufficient funds in account " + accountId + ". Attempted: " + attempted + ", balance: " + balance);
    }
}
