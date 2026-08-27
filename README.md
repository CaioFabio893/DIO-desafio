# Budgeting API - Spring Boot + Spring AI

API Inteligente de Orçamento Financeiro desenvolvida com Spring Boot e Spring AI, capaz de interpretar comandos de voz e executar operações financeiras reais.

## O que o projeto faz

Esta API permite gerenciar finanças pessoais através de comandos de voz ou texto, utilizando Inteligência Artificial para interpretar e executar as operações solicitadas.

### Funcionalidades

- **Transcrição de Áudio**: Converte arquivos de áudio em texto usando Whisper
- **Processamento com IA**: Interpreta comandos financeiros usando GPT-4o
- **Tool Calling**: Executa operações reais (criar, listar, buscar, deletar transações e consultar saldo)
- **Síntese de Voz**: Gera respostas em áudio usando TTS
- **CRUD de Transações**: API REST completa para gerenciar transações financeiras
- **Tratamento de Erros**: Exception handler global com respostas padronizadas
- **Autenticação JWT**: Segurança stateless com tokens JWT

## Como executar a aplicação

### Pré-requisitos

- Java 21+
- Gradle
- Chave API da OpenAI

### Configuração

1. Defina a variável de ambiente da API Key:
```bash
export OPENAI_API_KEY="sua-chave-aqui"
```

2. Execute a aplicação:
```bash
./gradlew bootRun
```

3. Ou usando Docker Compose:
```bash
docker-compose up
```

## Autenticação

### Usuários disponíveis

| Usuário | Senha | Roles |
|---------|-------|-------|
| admin | admin | USER, ADMIN |
| user | user | USER |

### Obter token JWT

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

**Response:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "admin",
    "message": "Login realizado com sucesso"
}
```

### Usar token nas requisições

Adicione o header `Authorization: Bearer {token}` em todas as requisições autenticadas:

```bash
curl -X GET http://localhost:8080/api/transactions \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

### Endpoints públicos (não precisam de token)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/auth/login` | Login e obter token |

### Endpoints protegidos (precisam de token)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/transactions` | Criar transação |
| GET | `/api/transactions` | Listar todas |
| GET | `/api/transactions/{id}` | Buscar por ID |
| GET | `/api/transactions/balance` | Consultar saldo |
| GET | `/api/transactions/type/{type}` | Filtrar por tipo |
| DELETE | `/api/transactions/{id}` | Deletar transação |
| POST | `/api/ai/voice` | Processar comando de voz |
| POST | `/api/ai/chat` | Processar comando de texto |

### Erros de autenticação

**401 Unauthorized** (token ausente ou inválido):
```json
{
    "timestamp": "2026-08-27T02:45:00",
    "status": 401,
    "error": "Unauthorized",
    "message": "Acesso não autorizado. Token JWT ausente ou inválido."
}
```

**401 Unauthorized** (credenciais inválidas no login):
```json
{
    "timestamp": "2026-08-27T02:45:00",
    "status": 401,
    "error": "Unauthorized",
    "message": "Credenciais inválidas"
}
```

## Endpoints da API

### Transações

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/transactions` | Criar transação |
| GET | `/api/transactions` | Listar todas |
| GET | `/api/transactions/{id}` | Buscar por ID |
| GET | `/api/transactions/balance` | Consultar saldo |
| GET | `/api/transactions/type/{type}` | Filtrar por tipo (INCOME/EXPENSE) |
| DELETE | `/api/transactions/{id}` | Deletar transação |

### Exemplo de requisição

**Criar transação:**
```json
POST /api/transactions
{
    "description": "Salário",
    "amount": 5000.00,
    "type": "INCOME"
}
```

**Response 201 Created:**
```json
{
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "description": "Salário",
    "amount": 5000.00,
    "type": "INCOME",
    "createdAt": "2026-08-27T02:21:00"
}
```

**Erro de validação 400 Bad Request:**
```json
{
    "timestamp": "2026-08-27T02:21:00",
    "status": 400,
    "error": "Bad Request",
    "message": "description: Descrição é obrigatória, amount: Valor deve ser maior que zero"
}
```

### IA

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/ai/voice` | Processar comando de voz (multipart/form-data) |
| POST | `/api/ai/chat` | Processar comando de texto |

### Exemplo de comando via chat

```json
POST /api/ai/chat
{
    "message": "Quero registrar uma despesa de 50 reais no mercado"
}
```

**Response:**
```json
{
    "message": "Quero registrar uma despesa de 50 reais no mercado",
    "response": "Transação criada: Mercado - EXPENSE de R$ 50.00 (ID: ...)"
}
```

### Exemplo de comando de voz

```bash
curl -X POST http://localhost:8080/api/ai/voice \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -F "audio=@audio.ogg"
```

A resposta será um arquivo de áudio (MP3) com a resposta do assistente.

## Tecnologias utilizadas

- **Spring Boot 3.4.1** - Framework principal
- **Spring AI 1.0.0-M6** - Integração com IA
- **Spring Security** - Autenticação e autorização
- **Spring Data JPA** - Persistência de dados
- **H2 Database** - Banco de dados em memória (desenvolvimento)
- **OpenAI API** - GPT-4o, Whisper, TTS
- **Java 21** - Versão do JDK
- **Gradle 9.7** - Build tool
- **JJWT** - Biblioteca JWT

## Arquitetura

O projeto segue o padrão **Domain-Driven Design** com separação em camadas:

```
com.example.budgeting/
├── domain/                  # Modelo de domínio e contratos
│   ├── model/               # Entidades e value objects
│   │   ├── Transaction.java
│   │   ├── TransactionId.java
│   │   └── TransactionType.java
│   └── repository/          # Contratos de repositório
│       └── TransactionRepository.java
├── application/             # Casos de uso
│   ├── usecase/             # Lógica de negócio
│   │   ├── CreateTransactionUseCase.java
│   │   ├── FindTransactionByIdUseCase.java
│   │   ├── ListTransactionsUseCase.java
│   │   ├── GetBalanceUseCase.java
│   │   └── DeleteTransactionUseCase.java
│   └── tool/                # Ferramentas para Tool Calling
│       └── TransactionTool.java
├── infrastructure/          # Adaptadores
│   ├── persistence/         # JPA entities e repositórios
│   │   ├── TransactionEntity.java
│   │   ├── TransactionJpaRepository.java
│   │   └── TransactionRepositoryAdapter.java
│   ├── rest/                # Controllers REST
│   │   ├── TransactionController.java
│   │   ├── AiController.java
│   │   ├── AuthController.java
│   │   ├── dto/
│   │   │   ├── TransactionRequest.java
│   │   │   └── TransactionResponse.java
│   │   └── exception/
│   │       └── GlobalExceptionHandler.java
│   └── ai/                  # Serviços de IA
│       ├── AiChatService.java
│       ├── SpeechToTextService.java
│       └── TextToSpeechService.java
└── config/                  # Configurações
    ├── AiConfig.java
    └── security/
        ├── SecurityConfig.java
        ├── JwtConfig.java
        ├── JwtTokenProvider.java
        └── JwtAuthenticationFilter.java
```

## Testes

### Executar testes

```bash
./gradlew test
```

### Suite de testes (61 testes)

| Camada | Teste | Testes |
|--------|-------|--------|
| Domain | TransactionTest | 4 |
| Domain | TransactionIdTest | 4 |
| Application | CreateTransactionUseCaseTest | 2 |
| Application | FindTransactionByIdUseCaseTest | 2 |
| Application | ListTransactionsUseCaseTest | 4 |
| Application | GetBalanceUseCaseTest | 3 |
| Application | DeleteTransactionUseCaseTest | 1 |
| Application | TransactionToolTest | 9 |
| Infrastructure | TransactionControllerTest | 8 |
| Infrastructure | TransactionRepositoryAdapterTest | 6 |
| Infrastructure | AiControllerTest | 2 |
| Infrastructure | AuthControllerTest | 5 |
| Infrastructure | TransactionResponseTest | 2 |
| Infrastructure | GlobalExceptionHandlerTest | 3 |
| Context | BudgetingApplicationTests | 1 |

### O que cada teste verifica

#### Domain Layer (Testes puros, sem mocks)

**TransactionTest** - Testa o modelo de domínio:
- `shouldCreateTransactionWithFactoryMethod`: Verifica se `Transaction.create()` gera ID único, data atual e todos os campos corretos
- `shouldCreateExpenseTransaction`: Verifica criação de transação do tipo EXPENSE
- `shouldCreateTransactionWithConstructor`: Verifica se o construtor direto funciona corretamente
- `shouldGenerateUniqueIdsForDifferentTransactions`: Verifica que cada transação tem ID diferente

**TransactionIdTest** - Testa o Value Object de identificação:
- `shouldGenerateUniqueIds`: Verifica que `TransactionId.generate()` gera UUIDs únicos
- `shouldCreateFromValidUuid`: Verifica se `TransactionId.of()` converte string para UUID válido
- `shouldThrowOnInvalidUuid`: Verifica que lança exceção com UUID inválido
- `shouldBeEqualForSameUuid`: Verifica igualdade baseada no UUID

#### Application Layer (Testes com mock do Repository)

**CreateTransactionUseCaseTest**:
- `shouldCreateTransaction`: Verifica que cria transação e salva no repositório
- `shouldCreateExpenseTransaction`: Verifica criação de despesa

**FindTransactionByIdUseCaseTest**:
- `shouldFindTransactionById`: Verifica busca por ID existente retorna Optional com transação
- `shouldReturnEmptyWhenNotFound`: Verifica que busca por ID inexistente retorna Optional vazio

**ListTransactionsUseCaseTest**:
- `shouldReturnAllTransactions`: Verifica retorno de todas as transações
- `shouldReturnEmptyListWhenNoTransactions`: Verifica retorno de lista vazia quando não há dados
- `shouldReturnTransactionsByType`: Verifica filtro por tipo INCOME
- `shouldReturnEmptyListWhenNoTransactionsOfGivenType`: Verifica retorno vazio para tipo sem transações

**GetBalanceUseCaseTest**:
- `shouldReturnPositiveBalance`: Verifica cálculo: 5000 - 25.50 = 4974.50
- `shouldReturnZeroBalanceWhenNoTransactions`: Verifica saldo zero sem transações
- `shouldReturnNegativeBalance`: Verifica saldo negativo: 1000 - 1500 = -500

**DeleteTransactionUseCaseTest**:
- `shouldDeleteTransaction`: Verifica que deleteById é chamado no repositório

**TransactionToolTest** (Tool Calling da IA):
- `shouldCreateTransaction`: Verifica que ferramenta cria transação e retorna mensagem formatada
- `shouldFindTransactionById`: Verifica busca por ID via ferramenta da IA
- `shouldReturnNotFoundWhenIdNotExists`: Verifica mensagem quando transação não encontrada
- `shouldListTransactions`: Verifica listagem de transações formatada
- `shouldReturnMessageWhenNoTransactions`: Verifica mensagem quando lista está vazia
- `shouldGetBalance`: Verifica exibição do saldo formatado
- `shouldListTransactionsByType`: Verifica filtro por tipo via ferramenta
- `shouldReturnMessageWhenNoTransactionsOfGivenType`: Verifica mensagem quando tipo não encontrado
- `shouldDeleteTransaction`: Verifica exclusão via ferramenta da IA

#### Infrastructure Layer (Testes com MockMvc e mocks)

**TransactionControllerTest** (Testes de integração REST):
- `shouldCreateTransaction`: POST /api/transactions retorna 201 com JSON correto
- `shouldFindTransactionById`: GET /api/transactions/{id} retorna 200 com transação
- `shouldReturnNotFoundWhenIdNotExists`: GET com ID inválido retorna 404
- `shouldListAllTransactions`: GET /api/transactions retorna 200 com array
- `shouldReturnEmptyListWhenNoTransactions`: Retorna array vazio quando sem dados
- `shouldGetBalance`: GET /api/transactions/balance retorna saldo
- `shouldDeleteTransaction`: DELETE /api/transactions/{id} retorna 204
- `shouldReturnBadRequestWhenInvalidData`: POST com dados inválidos retorna 400

**TransactionRepositoryAdapterTest** (Testes de adaptação JPA):
- `shouldSaveTransaction`: Verifica conversão de domínio para entidade JPA e persistência
- `shouldFindTransactionById`: Verifica busca e conversão de entidade para domínio
- `shouldReturnEmptyWhenIdNotFound`: Verifica Optional vazio em busca sem resultado
- `shouldFindAllTransactions`: Verifica listagem de todas as entidades
- `shouldFindByType`: Verifica filtro por tipo no repositório JPA
- `shouldDeleteById`: Verifica exclusão via repositório JPA

**AiControllerTest** (Testes do controller de IA):
- `shouldProcessChatMessage`: POST /api/ai/chat retorna resposta da IA
- `shouldProcessVoiceCommand`: POST /api/ai/voice processa áudio e retorna MP3

**AuthControllerTest** (Testes de autenticação):
- `shouldLoginSuccessfully`: POST /api/auth/login com credenciais válidas retorna token JWT
- `shouldReturnUnauthorizedForInvalidCredentials`: POST /api/auth/login com senha errada retorna 401
- `shouldAccessProtectedEndpointWithValidToken`: Endpoint protegido com token válido retorna 200
- `shouldReturnUnauthorizedForProtectedEndpointWithoutToken`: Endpoint protegido sem token retorna 401
- `shouldAllowAccessToPublicEndpoints`: Endpoint público funciona sem autenticação

**TransactionResponseTest** (Testes de DTO):
- `shouldMapFromDomainTransaction`: Verifica mapeamento correto de domínio para response
- `shouldMapExpenseTransaction`: Verifica mapeamento de despesa

**GlobalExceptionHandlerTest** (Testes de tratamento de erros):
- `shouldReturnBadRequestForInvalidType`: Tipo inválido retorna 400 com JSON de erro
- `shouldReturnBadRequestForInvalidBody`: Body inválido retorna 400 com erros de validação
- `shouldReturnNotFoundForInvalidId`: ID inexistente retorna 404

#### Context Layer

**BudgetingApplicationTests**:
- `contextLoads`: Verifica que a aplicação Spring Boot inicia corretamente

### Estratégia de testes

| Tipo | Ferramenta | O que testa |
|------|------------|-------------|
| **Unitários** | JUnit 5 + Mockito | Lógica de negócio isolada com mocks |
| **Integração REST** | MockMvc + @WebMvcTest | Controllers HTTP com respostas corretas |
| **Integração Spring** | @SpringBootTest | Contexto completo da aplicação |
| **Repository** | Mockito | Adaptador JPA com mocks do repositório |
| **Security** | @WithMockUser | Autenticação e autorização |

## Como testar o fluxo principal

1. **Fazer login e obter token:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

2. **Criar uma transação via REST:**
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -d '{"description":"Almoço","amount":25.50,"type":"EXPENSE"}'
```

3. **Listar transações:**
```bash
curl http://localhost:8080/api/transactions \
  -H "Authorization: Bearer {token}"
```

4. **Buscar transação por ID:**
```bash
curl http://localhost:8080/api/transactions/{id} \
  -H "Authorization: Bearer {token}"
```

5. **Consultar saldo:**
```bash
curl http://localhost:8080/api/transactions/balance \
  -H "Authorization: Bearer {token}"
```

6. **Deletar transação:**
```bash
curl -X DELETE http://localhost:8080/api/transactions/{id} \
  -H "Authorization: Bearer {token}"
```

7. **Testar chat com IA:**
```bash
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -d '{"message":"Quanto tenho de saldo?"}'
```

8. **Testar comando de voz:**
```bash
curl -X POST http://localhost:8080/api/ai/voice \
  -H "Authorization: Bearer {token}" \
  -F "audio=@audio.ogg"
```

## Melhorias implementadas

1. **Fluxo completo de voz**: Áudio → Texto → IA → Ação → Resposta em áudio
2. **CRUD completo**: Criar, listar, buscar por ID, filtrar por tipo e deletar transações
3. **Tool Calling avançado**: IA pode criar, buscar, listar e deletar transações
4. **Validação de entrada**: Usando Jakarta Validation com mensagens de erro em português
5. **Tratamento de erros**: Exception handler global com respostas padronizadas
6. **Autenticação JWT**: Segurança stateless com tokens de 24h de validade
7. **Usuários mock**: Dois usuários pré-configurados (admin e user)
8. **Arquitetura limpa**: DDD com separação de responsabilidades em camadas
9. **Testes abrangentes**: 61 testes cobrindo todas as camadas incluindo security
10. **Docker**: Suporte a containerização

## O que aprendi durante o desafio

- Integração de IA com Spring Boot usando Spring AI 1.0.0-M6
- Implementação de Tool Calling para execução de funções reais
- Transcrição de áudio com Whisper
- Síntese de voz com TTS
- Arquitetura limpa com DDD
- Tratamento centralizado de erros com @RestControllerAdvice
- Jakarta Validation para validação de DTOs
- Spring Security com JWT para autenticação stateless
- Testes unitários e de integração com Mockito e MockMvc
- Testes de segurança com @WithMockUser

## Licença

Projeto educacional - DIO Spring Boot Learning Track
