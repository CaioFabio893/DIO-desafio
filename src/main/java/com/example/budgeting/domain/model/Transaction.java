package com.example.budgeting.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private final TransactionId id;
    private final String description;
    private final BigDecimal amount;
    private final TransactionType type;
    private final LocalDateTime createdAt;

    public Transaction(TransactionId id, String description, BigDecimal amount, TransactionType type, LocalDateTime createdAt) {
        this.id = id;
        this.description = description;
        this.amount = amount;
        this.type = type;
        this.createdAt = createdAt;
    }

    public static Transaction create(String description, BigDecimal amount, TransactionType type) {
        return new Transaction(
                TransactionId.generate(),
                description,
                amount,
                type,
                LocalDateTime.now()
        );
    }

    public TransactionId getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
