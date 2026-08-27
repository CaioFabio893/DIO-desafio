package com.example.budgeting.application.usecase;

import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionType;
import com.example.budgeting.domain.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateTransactionUseCaseTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private CreateTransactionUseCase useCase;

    private Transaction mockTransaction;

    @BeforeEach
    void setUp() {
        mockTransaction = Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);
    }

    @Test
    void shouldCreateTransaction() {
        when(repository.save(any(Transaction.class))).thenReturn(mockTransaction);

        Transaction result = useCase.execute("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);

        assertNotNull(result);
        assertEquals("Salário", result.getDescription());
        assertEquals(new BigDecimal("5000.00"), result.getAmount());
        assertEquals(TransactionType.INCOME, result.getType());
    }

    @Test
    void shouldCreateExpenseTransaction() {
        Transaction expense = Transaction.create("Almoço", new BigDecimal("25.50"), TransactionType.EXPENSE);
        when(repository.save(any(Transaction.class))).thenReturn(expense);

        Transaction result = useCase.execute("Almoço", new BigDecimal("25.50"), TransactionType.EXPENSE);

        assertNotNull(result);
        assertEquals("Almoço", result.getDescription());
        assertEquals(TransactionType.EXPENSE, result.getType());
    }
}
