package com.example.budgeting.application.tool;

import com.example.budgeting.application.usecase.*;
import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionToolTest {

    @Mock
    private CreateTransactionUseCase createTransactionUseCase;

    @Mock
    private FindTransactionByIdUseCase findTransactionByIdUseCase;

    @Mock
    private ListTransactionsUseCase listTransactionsUseCase;

    @Mock
    private GetBalanceUseCase getBalanceUseCase;

    @Mock
    private DeleteTransactionUseCase deleteTransactionUseCase;

    @InjectMocks
    private TransactionTool transactionTool;

    @Test
    void shouldCreateTransaction() {
        Transaction transaction = Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);
        when(createTransactionUseCase.execute(any(), any(), any())).thenReturn(transaction);

        String result = transactionTool.createTransaction("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);

        assertTrue(result.contains("Transação criada"));
        assertTrue(result.contains("Salário"));
        assertTrue(result.contains("INCOME"));
        assertTrue(result.contains("5000.00"));
    }

    @Test
    void shouldFindTransactionById() {
        Transaction transaction = Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);
        when(findTransactionByIdUseCase.execute(any())).thenReturn(Optional.of(transaction));

        String result = transactionTool.findTransactionById(transaction.getId().value().toString());

        assertTrue(result.contains("Transação encontrada"));
        assertTrue(result.contains("Salário"));
    }

    @Test
    void shouldReturnNotFoundWhenIdNotExists() {
        when(findTransactionByIdUseCase.execute(any())).thenReturn(Optional.empty());

        String result = transactionTool.findTransactionById("invalid-id");

        assertEquals("Transação não encontrada.", result);
    }

    @Test
    void shouldListTransactions() {
        when(listTransactionsUseCase.execute()).thenReturn(Arrays.asList(
                Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME),
                Transaction.create("Almoço", new BigDecimal("25.50"), TransactionType.EXPENSE)
        ));

        String result = transactionTool.listTransactions();

        assertTrue(result.contains("Transações registradas"));
        assertTrue(result.contains("Salário"));
        assertTrue(result.contains("Almoço"));
    }

    @Test
    void shouldReturnMessageWhenNoTransactions() {
        when(listTransactionsUseCase.execute()).thenReturn(Collections.emptyList());

        String result = transactionTool.listTransactions();

        assertEquals("Nenhuma transação registrada.", result);
    }

    @Test
    void shouldGetBalance() {
        when(getBalanceUseCase.execute()).thenReturn(new BigDecimal("4974.50"));

        String result = transactionTool.getBalance();

        assertTrue(result.contains("Saldo atual"));
        assertTrue(result.contains("4974.50"));
    }

    @Test
    void shouldListTransactionsByType() {
        when(listTransactionsUseCase.executeByType(TransactionType.INCOME)).thenReturn(Arrays.asList(
                Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME),
                Transaction.create("Freelance", new BigDecimal("1000.00"), TransactionType.INCOME)
        ));

        String result = transactionTool.listTransactionsByType(TransactionType.INCOME);

        assertTrue(result.contains("INCOME"));
        assertTrue(result.contains("Salário"));
        assertTrue(result.contains("Freelance"));
    }

    @Test
    void shouldReturnMessageWhenNoTransactionsOfGivenType() {
        when(listTransactionsUseCase.executeByType(TransactionType.EXPENSE)).thenReturn(Collections.emptyList());

        String result = transactionTool.listTransactionsByType(TransactionType.EXPENSE);

        assertTrue(result.contains("Nenhuma transação do tipo EXPENSE encontrada"));
    }

    @Test
    void shouldDeleteTransaction() {
        doNothing().when(deleteTransactionUseCase).execute(any());

        String result = transactionTool.deleteTransaction("some-uuid");

        assertEquals("Transação deletada com sucesso.", result);
    }
}
