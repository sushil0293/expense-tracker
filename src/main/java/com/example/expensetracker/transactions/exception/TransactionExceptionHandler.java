package com.example.expensetracker.transactions.exception;

import com.example.expensetracker.transactions.dto.ValidationErrorResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class TransactionExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse("Transaction validation failed", fieldErrors));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ValidationErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();
            fieldErrors.put(fieldName, violation.getMessage());
        });
        return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse("Transaction validation failed", fieldErrors));
    }

    @ExceptionHandler(TransactionValidationException.class)
    public ResponseEntity<ValidationErrorResponse> handleTransactionValidation(
            TransactionValidationException exception) {
        return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse("Transaction validation failed",
                        exception.getFieldErrors()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ValidationErrorResponse> handleUnreadableMessage(
            HttpMessageNotReadableException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        fieldErrors.put("request", "Request contains an invalid or malformed field value");
        return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse("Transaction validation failed", fieldErrors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ValidationErrorResponse> handleUnexpected(Exception exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ValidationErrorResponse("Unexpected server error", fieldErrors));
    }
}
