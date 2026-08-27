package com.example.budgeting.infrastructure.rest.dto;

import com.example.budgeting.domain.model.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransactionRequest(
        @NotBlank(message = "Descrição é obrigatória") String description,
        @NotNull(message = "Valor é obrigatório") @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero") BigDecimal amount,
        @NotNull(message = "Tipo é obrigatório") TransactionType type
) {}
