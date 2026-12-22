package com.example.expensetracker.transactions.service;

import com.example.expensetracker.transactions.domain.TransactionCategory;
import com.example.expensetracker.transactions.domain.TransactionType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionCategoryTest {

    @Test
    void expenseOnlyCategoriesAreRejectedForIncome() {
        assertFalse(TransactionCategory.FOOD.isValidFor(TransactionType.INCOME));
        assertFalse(TransactionCategory.TRANSPORT.isValidFor(TransactionType.INCOME));
        assertFalse(TransactionCategory.HOUSING.isValidFor(TransactionType.INCOME));
        assertFalse(TransactionCategory.UTILITIES.isValidFor(TransactionType.INCOME));
        assertFalse(TransactionCategory.HEALTH.isValidFor(TransactionType.INCOME));
        assertFalse(TransactionCategory.ENTERTAINMENT.isValidFor(TransactionType.INCOME));
        assertFalse(TransactionCategory.SHOPPING.isValidFor(TransactionType.INCOME));
    }

    @Test
    void expenseOnlyCategoriesAreAcceptedForExpense() {
        assertTrue(TransactionCategory.FOOD.isValidFor(TransactionType.EXPENSE));
        assertTrue(TransactionCategory.TRANSPORT.isValidFor(TransactionType.EXPENSE));
        assertTrue(TransactionCategory.HOUSING.isValidFor(TransactionType.EXPENSE));
        assertTrue(TransactionCategory.UTILITIES.isValidFor(TransactionType.EXPENSE));
        assertTrue(TransactionCategory.HEALTH.isValidFor(TransactionType.EXPENSE));
        assertTrue(TransactionCategory.ENTERTAINMENT.isValidFor(TransactionType.EXPENSE));
        assertTrue(TransactionCategory.SHOPPING.isValidFor(TransactionType.EXPENSE));
    }

    @Test
    void incomeOnlyCategoriesAreAcceptedOnlyForIncome() {
        assertTrue(TransactionCategory.SALARY.isValidFor(TransactionType.INCOME));
        assertTrue(TransactionCategory.FREELANCE.isValidFor(TransactionType.INCOME));
        assertFalse(TransactionCategory.SALARY.isValidFor(TransactionType.EXPENSE));
        assertFalse(TransactionCategory.FREELANCE.isValidFor(TransactionType.EXPENSE));
    }

    @Test
    void otherIsValidForBothTransactionTypes() {
        assertTrue(TransactionCategory.OTHER.isValidFor(TransactionType.INCOME));
        assertTrue(TransactionCategory.OTHER.isValidFor(TransactionType.EXPENSE));
    }
}
