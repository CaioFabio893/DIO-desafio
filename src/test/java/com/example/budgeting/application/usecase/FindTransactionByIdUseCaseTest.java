package com.example.budgeting.application.usecase;

import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionId;
import com.example.budgeting.domain.model.TransactionType;
import com.example.budgeting.domain.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindTransactionByIdUseCaseTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private FindTransactionByIdUseCase useCase;

    @Test
    void shouldFindTransactionById() {
        Transaction transaction = Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);
        when(repository.findById(any(TransactionId.class))).thenReturn(Optional.of(transaction));

        var result = useCase.execute(transaction.getId().value().toString());

        assertTrue(result.isPresent());
        assertEquals("Salário", result.get().getDescription());
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        when(repository.findById(any(TransactionId.class))).thenReturn(Optional.empty());

        var result = useCase.execute("00000000-0000-0000-0000-000000000000");

        assertTrue(result.isEmpty());
    }
}
