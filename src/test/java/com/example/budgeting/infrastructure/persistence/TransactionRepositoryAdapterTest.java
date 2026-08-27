package com.example.budgeting.infrastructure.persistence;

import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionId;
import com.example.budgeting.domain.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionRepositoryAdapterTest {

    @Mock
    private TransactionJpaRepository jpaRepository;

    @InjectMocks
    private TransactionRepositoryAdapter adapter;

    @Test
    void shouldSaveTransaction() {
        Transaction transaction = Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);
        when(jpaRepository.save(any(TransactionEntity.class))).thenReturn(new TransactionEntity());

        Transaction result = adapter.save(transaction);

        assertNotNull(result);
        assertEquals("Salário", result.getDescription());
        assertEquals(new BigDecimal("5000.00"), result.getAmount());
        assertEquals(TransactionType.INCOME, result.getType());
        verify(jpaRepository, times(1)).save(any(TransactionEntity.class));
    }

    @Test
    void shouldFindTransactionById() {
        UUID uuid = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        TransactionEntity entity = new TransactionEntity(uuid, "Almoço", new BigDecimal("25.50"), TransactionType.EXPENSE, now);
        when(jpaRepository.findById(uuid)).thenReturn(Optional.of(entity));

        Optional<Transaction> result = adapter.findById(new TransactionId(uuid));

        assertTrue(result.isPresent());
        assertEquals("Almoço", result.get().getDescription());
        assertEquals(new BigDecimal("25.50"), result.get().getAmount());
        assertEquals(TransactionType.EXPENSE, result.get().getType());
    }

    @Test
    void shouldReturnEmptyWhenIdNotFound() {
        UUID uuid = UUID.randomUUID();
        when(jpaRepository.findById(uuid)).thenReturn(Optional.empty());

        Optional<Transaction> result = adapter.findById(new TransactionId(uuid));

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindAllTransactions() {
        LocalDateTime now = LocalDateTime.now();
        when(jpaRepository.findAll()).thenReturn(Arrays.asList(
                new TransactionEntity(UUID.randomUUID(), "Salário", new BigDecimal("5000.00"), TransactionType.INCOME, now),
                new TransactionEntity(UUID.randomUUID(), "Almoço", new BigDecimal("25.50"), TransactionType.EXPENSE, now)
        ));

        var transactions = adapter.findAll();

        assertEquals(2, transactions.size());
        assertEquals("Salário", transactions.get(0).getDescription());
        assertEquals("Almoço", transactions.get(1).getDescription());
    }

    @Test
    void shouldFindByType() {
        LocalDateTime now = LocalDateTime.now();
        when(jpaRepository.findByType(TransactionType.INCOME)).thenReturn(Arrays.asList(
                new TransactionEntity(UUID.randomUUID(), "Salário", new BigDecimal("5000.00"), TransactionType.INCOME, now)
        ));

        var transactions = adapter.findByType(TransactionType.INCOME);

        assertEquals(1, transactions.size());
        assertEquals(TransactionType.INCOME, transactions.get(0).getType());
    }

    @Test
    void shouldDeleteById() {
        UUID uuid = UUID.randomUUID();
        doNothing().when(jpaRepository).deleteById(uuid);

        adapter.deleteById(new TransactionId(uuid));

        verify(jpaRepository, times(1)).deleteById(uuid);
    }
}
