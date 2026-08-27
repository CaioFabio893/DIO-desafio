package com.example.budgeting.application.usecase;

import com.example.budgeting.domain.model.TransactionId;
import com.example.budgeting.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class DeleteTransactionUseCase {
    private final TransactionRepository repository;

    public DeleteTransactionUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public void execute(String id) {
        repository.deleteById(TransactionId.of(id));
    }
}
