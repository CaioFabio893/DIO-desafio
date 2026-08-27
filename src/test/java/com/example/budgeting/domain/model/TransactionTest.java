package com.example.budgeting.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void shouldCreateTransactionWithFactoryMethod() {
        Transaction transaction = Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);

        assertNotNull(transaction.getId());
        assertEquals("Salário", transaction.getDescription());
        assertEquals(new BigDecimal("5000.00"), transaction.getAmount());
        assertEquals(TransactionType.INCOME, transaction.getType());
        assertNotNull(transaction.getCreatedAt());
        assertTrue(transaction.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    void shouldCreateExpenseTransaction() {
        Transaction transaction = Transaction.create("Almoço", new BigDecimal("25.50"), TransactionType.EXPENSE);

        assertNotNull(transaction.getId());
        assertEquals("Almoço", transaction.getDescription());
        assertEquals(new BigDecimal("25.50"), transaction.getAmount());
        assertEquals(TransactionType.EXPENSE, transaction.getType());
    }

    @Test
    void shouldCreateTransactionWithConstructor() {
        TransactionId id = TransactionId.generate();
        LocalDateTime now = LocalDateTime.now();
        Transaction transaction = new Transaction(id, "Teste", new BigDecimal("100.00"), TransactionType.INCOME, now);

        assertEquals(id, transaction.getId());
        assertEquals("Teste", transaction.getDescription());
        assertEquals(new BigDecimal("100.00"), transaction.getAmount());
        assertEquals(TransactionType.INCOME, transaction.getType());
        assertEquals(now, transaction.getCreatedAt());
    }

    @Test
    void shouldGenerateUniqueIdsForDifferentTransactions() {
        Transaction t1 = Transaction.create("Um", BigDecimal.TEN, TransactionType.INCOME);
        Transaction t2 = Transaction.create("Dois", BigDecimal.TEN, TransactionType.EXPENSE);

        assertNotEquals(t1.getId(), t2.getId());
    }
}
