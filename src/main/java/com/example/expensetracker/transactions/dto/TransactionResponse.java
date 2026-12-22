package com.example.expensetracker.transactions.dto;

import com.example.expensetracker.transactions.domain.TransactionCategory;
import com.example.expensetracker.transactions.domain.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionResponse {

    private Long id;
    private TransactionType type;
    private String amount;
    private TransactionCategory category;
    private LocalDate transactionDate;
    private String description;
    private LocalDateTime createdAt;

    public TransactionResponse() {
    }

    public TransactionResponse(Long id, TransactionType type, BigDecimal amount,
                               TransactionCategory category, LocalDate transactionDate,
                               String description, LocalDateTime createdAt) {
        this.id = id;
        this.type = type;
        this.amount = amount == null ? null : amount.setScale(2).toPlainString();
        this.category = category;
        this.transactionDate = transactionDate;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public String getAmount() {
        return amount;
    }

    public TransactionCategory getCategory() {
        return category;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
