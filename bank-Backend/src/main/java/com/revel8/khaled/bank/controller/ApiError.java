package com.revel8.khaled.bank.controller;

import java.time.Instant;
import lombok.Value;

@Value
public class ApiError {
    Instant timestamp = Instant.now();
    int status;
    String error;
    String message;
    String path;
}
