package com.example.budgeting.application.tool;

import com.example.budgeting.application.usecase.*;
import com.example.budgeting.domain.model.Transaction;
import com.example.budgeting.domain.model.TransactionType;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class TransactionTool {
    private final CreateTransactionUseCase createTransactionUseCase;
    private final FindTransactionByIdUseCase findTransactionByIdUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final GetBalanceUseCase getBalanceUseCase;
    private final DeleteTransactionUseCase deleteTransactionUseCase;

    public TransactionTool(CreateTransactionUseCase createTransactionUseCase,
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

    @Tool(description = "Cria uma nova transação financeira. Use INCOME para receitas e EXPENSE para despesas.")
    public String createTransaction(
            @ToolParam(description = "Descrição da transação") String description,
            @ToolParam(description = "Valor da transação") BigDecimal amount,
            @ToolParam(description = "Tipo: INCOME ou EXPENSE") TransactionType type) {
        Transaction transaction = createTransactionUseCase.execute(description, amount, type);
        return String.format("Transação criada: %s - %s de R$ %s (ID: %s)",
                transaction.getDescription(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getId().value());
    }

    @Tool(description = "Busca uma transação pelo seu ID.")
    public String findTransactionById(
            @ToolParam(description = "ID da transação (UUID)") String id) {
        return findTransactionByIdUseCase.execute(id)
                .map(t -> String.format("Transação encontrada: %s - %s de R$ %s (ID: %s)",
                        t.getDescription(), t.getType(), t.getAmount(), t.getId().value()))
                .orElse("Transação não encontrada.");
    }

    @Tool(description = "Lista todas as transações financeiras registradas.")
    public String listTransactions() {
        List<Transaction> transactions = listTransactionsUseCase.execute();
        if (transactions.isEmpty()) {
            return "Nenhuma transação registrada.";
        }
        StringBuilder sb = new StringBuilder("Transações registradas:\n");
        for (Transaction t : transactions) {
            sb.append(String.format("- %s: %s de R$ %s (ID: %s)\n",
                    t.getDescription(),
                    t.getType(),
                    t.getAmount(),
                    t.getId().value()));
        }
        return sb.toString();
    }

    @Tool(description = "Consulta o saldo atual da conta.")
    public String getBalance() {
        BigDecimal balance = getBalanceUseCase.execute();
        return String.format("Saldo atual: R$ %s", balance);
    }

    @Tool(description = "Lista transações por tipo. Use INCOME para receitas ou EXPENSE para despesas.")
    public String listTransactionsByType(
            @ToolParam(description = "Tipo: INCOME ou EXPENSE") TransactionType type) {
        List<Transaction> transactions = listTransactionsUseCase.executeByType(type);
        if (transactions.isEmpty()) {
            return String.format("Nenhuma transação do tipo %s encontrada.", type);
        }
        StringBuilder sb = new StringBuilder(String.format("Transações do tipo %s:\n", type));
        for (Transaction t : transactions) {
            sb.append(String.format("- %s: R$ %s (ID: %s)\n",
                    t.getDescription(),
                    t.getAmount(),
                    t.getId().value()));
        }
        return sb.toString();
    }

    @Tool(description = "Deleta uma transação pelo seu ID.")
    public String deleteTransaction(
            @ToolParam(description = "ID da transação (UUID)") String id) {
        deleteTransactionUseCase.execute(id);
        return "Transação deletada com sucesso.";
    }
}
