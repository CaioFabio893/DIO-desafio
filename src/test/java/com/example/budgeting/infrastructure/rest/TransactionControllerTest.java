package com.example.budgeting.infrastructure.rest;

import com.example.budgeting.application.usecase.*;
import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionType;
import com.example.budgeting.infrastructure.rest.dto.TransactionRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@AutoConfigureMockMvc(addFilters = false)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateTransactionUseCase createTransactionUseCase;

    @MockitoBean
    private FindTransactionByIdUseCase findTransactionByIdUseCase;

    @MockitoBean
    private ListTransactionsUseCase listTransactionsUseCase;

    @MockitoBean
    private GetBalanceUseCase getBalanceUseCase;

    @MockitoBean
    private DeleteTransactionUseCase deleteTransactionUseCase;

    private Transaction mockTransaction;

    @BeforeEach
    void setUp() {
        mockTransaction = Transaction.create("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);
    }

    @Test
    void shouldCreateTransaction() throws Exception {
        when(createTransactionUseCase.execute(any(), any(), any())).thenReturn(mockTransaction);

        TransactionRequest request = new TransactionRequest("Salário", new BigDecimal("5000.00"), TransactionType.INCOME);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("Salário"))
                .andExpect(jsonPath("$.amount").value(5000.00))
                .andExpect(jsonPath("$.type").value("INCOME"));
    }

    @Test
    void shouldFindTransactionById() throws Exception {
        when(findTransactionByIdUseCase.execute(any())).thenReturn(Optional.of(mockTransaction));

        mockMvc.perform(get("/api/transactions/" + mockTransaction.getId().value()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Salário"))
                .andExpect(jsonPath("$.type").value("INCOME"));
    }

    @Test
    void shouldReturnNotFoundWhenIdNotExists() throws Exception {
        when(findTransactionByIdUseCase.execute(any())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/transactions/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldListAllTransactions() throws Exception {
        when(listTransactionsUseCase.execute()).thenReturn(Arrays.asList(mockTransaction));

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Salário"));
    }

    @Test
    void shouldReturnEmptyListWhenNoTransactions() throws Exception {
        when(listTransactionsUseCase.execute()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldGetBalance() throws Exception {
        when(getBalanceUseCase.execute()).thenReturn(new BigDecimal("5000.00"));

        mockMvc.perform(get("/api/transactions/balance"))
                .andExpect(status().isOk())
                .andExpect(content().string("5000.00"));
    }

    @Test
    void shouldDeleteTransaction() throws Exception {
        doNothing().when(deleteTransactionUseCase).execute(any());

        mockMvc.perform(delete("/api/transactions/" + mockTransaction.getId().value()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnBadRequestWhenInvalidData() throws Exception {
        TransactionRequest invalidRequest = new TransactionRequest("", new BigDecimal("-1"), null);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
