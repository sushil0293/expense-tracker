package com.example.expensetracker.transactions.exception;

import java.util.LinkedHashMap;
import java.util.Map;

public class TransactionValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public TransactionValidationException(Map<String, String> fieldErrors) {
        super("Transaction validation failed");
        this.fieldErrors = fieldErrors == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(fieldErrors);
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
