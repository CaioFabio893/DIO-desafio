package com.example.budgeting.infrastructure.rest;

import com.example.budgeting.application.usecase.*;
import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionType;
import com.example.budgeting.infrastructure.rest.dto.TransactionRequest;
import com.example.budgeting.infrastructure.rest.dto.TransactionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final CreateTransactionUseCase createTransactionUseCase;
    private final FindTransactionByIdUseCase findTransactionByIdUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final GetBalanceUseCase getBalanceUseCase;
    private final DeleteTransactionUseCase deleteTransactionUseCase;

    public TransactionController(CreateTransactionUseCase createTransactionUseCase,
                                 FindTransactionByIdUseCase findTransactionByIdUseCase,
                                 ListTransactionsUseCase listTransactionsUseCase,
                                 GetBalanceUseCase getBalanceUseCase,
                                 DeleteTransactionUseCase deleteTransactionUseCase) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.findTransactionByIdUseCase = findTransactionByIdUseCase;
        this.listTransactionsUseCase = listTransactionsUseCase;
        this.getBalanceUseCase = getBalanceUseCase;
        this.deleteTransactionUseCase = deleteTransactionUseCase;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> create(@Valid @RequestBody TransactionRequest request) {
        Transaction transaction = createTransactionUseCase.execute(
                request.description(),
                request.amount(),
                request.type()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TransactionResponse.fromDomain(transaction));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> findById(@PathVariable String id) {
        return findTransactionByIdUseCase.execute(id)
                .map(t -> ResponseEntity.ok(TransactionResponse.fromDomain(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> listAll() {
        List<TransactionResponse> transactions = listTransactionsUseCase.execute().stream()
                .map(TransactionResponse::fromDomain)
                .toList();
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/balance")
    public ResponseEntity<BigDecimal> getBalance() {
        BigDecimal balance = getBalanceUseCase.execute();
        return ResponseEntity.ok(balance);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<TransactionResponse>> listByType(@PathVariable String type) {
        TransactionType transactionType = TransactionType.valueOf(type.toUpperCase());
        List<TransactionResponse> transactions = listTransactionsUseCase.executeByType(transactionType).stream()
                .map(TransactionResponse::fromDomain)
                .toList();
        return ResponseEntity.ok(transactions);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        deleteTransactionUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
