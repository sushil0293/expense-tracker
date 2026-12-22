package com.example.expensetracker.transactions.service;

import com.example.expensetracker.transactions.domain.Transaction;
import com.example.expensetracker.transactions.domain.TransactionType;
import com.example.expensetracker.transactions.dto.CreateTransactionRequest;
import com.example.expensetracker.transactions.dto.TransactionResponse;
import com.example.expensetracker.transactions.exception.TransactionValidationException;
import com.example.expensetracker.transactions.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionResponse create(CreateTransactionRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        if (request.getType() == null) {
            fieldErrors.put("type", "Type is required");
        } else if (request.getType().name() == TransactionType.INCOME.name()) {
            fieldErrors.put("type", "Only expense transactions are supported during the Expense MVP");
        }

        BigDecimal amount = request.getAmount();
        if (amount == null) {
            fieldErrors.put("amount", "Amount is required");
        } else if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            fieldErrors.put("amount", "Amount must be positive");
        } else if (amount.scale() > 2) {
            fieldErrors.put("amount", "Amount must have at most two decimal places");
        }

        if (request.getCategory() == null) {
            fieldErrors.put("category", "Category is required");
        } else if (request.getType() != null
                && !request.getCategory().isValidFor(request.getType())) {
            fieldErrors.put("category", "Category is not valid for the selected transaction type");
        }

        LocalDate transactionDate = request.getTransactionDate();
        if (transactionDate == null) {
            fieldErrors.put("transactionDate", "Transaction date is required");
        } else if (transactionDate.isAfter(LocalDate.now())) {
            fieldErrors.put("transactionDate", "Transaction date must not be in the future");
        }

        String description = request.getDescription();
        if (description != null) {
            description = description.trim();
            if (description.isEmpty()) {
                description = null;
            } else if (description.length() > 500) {
                fieldErrors.put("description", "Description must not exceed 500 characters");
            }
        }

        if (!fieldErrors.isEmpty()) {
            throw new TransactionValidationException(fieldErrors);
        }

        BigDecimal persistedAmount = amount.setScale(2);
        Transaction transaction = new Transaction();
        transaction.setType(request.getType());
        transaction.setAmount(persistedAmount);
        transaction.setCategory(request.getCategory());
        transaction.setTransactionDate(transactionDate);
        transaction.setDescription(description);

        Transaction saved = transactionRepository.save(transaction);

        return new TransactionResponse(
                saved.getId(),
                saved.getType(),
                saved.getAmount(),
                saved.getCategory(),
                saved.getTransactionDate(),
                saved.getDescription(),
                saved.getCreatedAt());
    }
}
