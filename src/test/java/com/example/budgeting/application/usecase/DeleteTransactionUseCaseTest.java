package com.example.budgeting.application.usecase;

import com.example.budgeting.domain.model.TransactionId;
import com.example.budgeting.domain.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DeleteTransactionUseCaseTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private DeleteTransactionUseCase useCase;

    @Test
    void shouldDeleteTransaction() {
        doNothing().when(repository).deleteById(any(TransactionId.class));

        useCase.execute(UUID.randomUUID().toString());

        verify(repository).deleteById(any(TransactionId.class));
    }
}
