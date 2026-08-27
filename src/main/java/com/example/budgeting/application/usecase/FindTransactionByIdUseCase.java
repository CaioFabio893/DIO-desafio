package com.example.budgeting.application.usecase;

import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionId;
import com.example.budgeting.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FindTransactionByIdUseCase {
    private final TransactionRepository repository;

    public FindTransactionByIdUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public Optional<Transaction> execute(String id) {
        return repository.findById(TransactionId.of(id));
    }
}
