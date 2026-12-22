package com.example.expensetracker.transactions.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class ValidationErrorResponse {

    private String message;
    private Map<String, String> fieldErrors;

    public ValidationErrorResponse() {
        this.fieldErrors = new LinkedHashMap<>();
    }

    public ValidationErrorResponse(String message, Map<String, String> fieldErrors) {
        this.message = message;
        this.fieldErrors = fieldErrors == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(fieldErrors);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }
}
