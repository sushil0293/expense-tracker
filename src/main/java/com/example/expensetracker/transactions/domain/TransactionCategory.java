package com.example.expensetracker.transactions.domain;

import java.util.Set;

public enum TransactionCategory {
    FOOD(TransactionType.EXPENSE),
    TRANSPORT(TransactionType.EXPENSE),
    HOUSING(TransactionType.EXPENSE),
    UTILITIES(TransactionType.EXPENSE),
    HEALTH(TransactionType.EXPENSE),
    ENTERTAINMENT(TransactionType.EXPENSE),
    SHOPPING(TransactionType.EXPENSE),
    SALARY(TransactionType.INCOME),
    FREELANCE(TransactionType.INCOME),
    OTHER(TransactionType.INCOME, TransactionType.EXPENSE);

    private final Set<TransactionType> allowedTypes;

    TransactionCategory(TransactionType... allowedTypes) {
        this.allowedTypes = Set.of(allowedTypes);
    }

    public boolean isValidFor(TransactionType transactionType) {
        return transactionType != null && allowedTypes.contains(transactionType);
    }
}
