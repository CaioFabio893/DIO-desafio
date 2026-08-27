package com.example.budgeting.application.usecase;

import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionType;
import com.example.budgeting.domain.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListTransactionsUseCaseTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private ListTransactionsUseCase useCase;

    @Test
    void shouldReturnAllTransactions() {
        when(repository.findAll()).thenReturn(Arrays.asList(
                Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME),
                Transaction.create("Almoço", new BigDecimal("25.50"), TransactionType.EXPENSE)
        ));

        var transactions = useCase.execute();

        assertEquals(2, transactions.size());
        assertEquals("Salário", transactions.get(0).getDescription());
        assertEquals("Almoço", transactions.get(1).getDescription());
    }

    @Test
    void shouldReturnEmptyListWhenNoTransactions() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        var transactions = useCase.execute();

        assertNotNull(transactions);
        assertTrue(transactions.isEmpty());
    }

    @Test
    void shouldReturnTransactionsByType() {
        when(repository.findByType(TransactionType.INCOME)).thenReturn(Arrays.asList(
                Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME),
                Transaction.create("Freelance", new BigDecimal("1000.00"), TransactionType.INCOME)
        ));

        var transactions = useCase.executeByType(TransactionType.INCOME);

        assertEquals(2, transactions.size());
        transactions.forEach(t -> assertEquals(TransactionType.INCOME, t.getType()));
    }

    @Test
    void shouldReturnEmptyListWhenNoTransactionsOfGivenType() {
        when(repository.findByType(TransactionType.EXPENSE)).thenReturn(Collections.emptyList());

        var transactions = useCase.executeByType(TransactionType.EXPENSE);

        assertNotNull(transactions);
        assertTrue(transactions.isEmpty());
    }
}
