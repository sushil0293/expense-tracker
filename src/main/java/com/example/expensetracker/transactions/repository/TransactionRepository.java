package com.example.expensetracker.transactions.repository;

import com.example.expensetracker.transactions.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
