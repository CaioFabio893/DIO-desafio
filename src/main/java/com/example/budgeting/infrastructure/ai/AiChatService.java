package com.example.budgeting.infrastructure.ai;

import com.example.budgeting.application.tool.TransactionTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

@Service
public class AiChatService {
    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);
    private final ChatClient chatClient;

    public AiChatService(ChatModel chatModel, TransactionTool transactionTool) {
        this.chatClient = ChatClient.builder(chatModel)
                .defaultTools(transactionTool)
                .defaultSystem("""
                        Você é um assistente financeiro inteligente que ajuda o usuário a gerenciar suas finanças.
                        Você pode criar transações, listar transações e consultar o saldo.
                        Responda de forma clara e objetiva em português brasileiro.
                        Use as ferramentas disponíveis para executar as ações solicitadas pelo usuário.
                        """)
                .build();
    }

    public String processCommand(String userMessage) {
        log.info("Processando comando: {}", userMessage);
        
        String response = chatClient.prompt()
                .user(userMessage)
                .call()
                .content();
        
        log.info("Resposta: {}", response);
        return response;
    }
}
