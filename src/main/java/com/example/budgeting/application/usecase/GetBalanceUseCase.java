package com.example.budgeting.application.usecase;

import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionType;
import com.example.budgeting.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GetBalanceUseCase {
    private final TransactionRepository repository;

    public GetBalanceUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public BigDecimal execute() {
        List<Transaction> transactions = repository.findAll();
        return transactions.stream()
                .map(t -> t.getType() == TransactionType.INCOME ? t.getAmount() : t.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
