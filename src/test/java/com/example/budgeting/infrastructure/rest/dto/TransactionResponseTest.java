package com.example.budgeting.infrastructure.rest.dto;

import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionResponseTest {

    @Test
    void shouldMapFromDomainTransaction() {
        Transaction transaction = Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);

        TransactionResponse response = TransactionResponse.fromDomain(transaction);

        assertNotNull(response.id());
        assertEquals(transaction.getId().value().toString(), response.id());
        assertEquals("Salário", response.description());
        assertEquals(new BigDecimal("5000.00"), response.amount());
        assertEquals(TransactionType.INCOME, response.type());
        assertNotNull(response.createdAt());
    }

    @Test
    void shouldMapExpenseTransaction() {
        Transaction transaction = Transaction.create("Almoço", new BigDecimal("25.50"), TransactionType.EXPENSE);

        TransactionResponse response = TransactionResponse.fromDomain(transaction);

        assertEquals("Almoço", response.description());
        assertEquals(new BigDecimal("25.50"), response.amount());
        assertEquals(TransactionType.EXPENSE, response.type());
    }
}
