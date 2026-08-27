package com.example.budgeting.infrastructure.rest.dto;

import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        String id,
        String description,
        BigDecimal amount,
        TransactionType type,
        LocalDateTime createdAt
) {
    public static TransactionResponse fromDomain(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId().value().toString(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getCreatedAt()
        );
    }
}
