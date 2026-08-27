package com.example.budgeting.domain.repository;

import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionId;
import com.example.budgeting.domain.model.TransactionType;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    Transaction save(Transaction transaction);
    Optional<Transaction> findById(TransactionId id);
    List<Transaction> findAll();
    List<Transaction> findByType(TransactionType type);
    void deleteById(TransactionId id);
}
