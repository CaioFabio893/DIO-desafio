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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetBalanceUseCaseTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private GetBalanceUseCase useCase;

    @Test
    void shouldReturnPositiveBalance() {
        when(repository.findAll()).thenReturn(Arrays.asList(
                Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME),
                Transaction.create("Almoço", new BigDecimal("25.50"), TransactionType.EXPENSE)
        ));

        BigDecimal balance = useCase.execute();

        assertEquals(new BigDecimal("4974.50"), balance);
    }

    @Test
    void shouldReturnZeroBalanceWhenNoTransactions() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        BigDecimal balance = useCase.execute();

        assertEquals(BigDecimal.ZERO, balance);
    }

    @Test
    void shouldReturnNegativeBalance() {
        when(repository.findAll()).thenReturn(Arrays.asList(
                Transaction.create("Salário", new BigDecimal("1000.00"), TransactionType.INCOME),
                Transaction.create("Conta", new BigDecimal("1500.00"), TransactionType.EXPENSE)
        ));

        BigDecimal balance = useCase.execute();

        assertEquals(new BigDecimal("-500.00"), balance);
    }
}
