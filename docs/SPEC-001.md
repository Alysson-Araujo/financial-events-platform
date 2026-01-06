# SPEC-001-Plataforma de Processamento Assíncrono de Eventos Financeiros

## Background

Sistemas corporativos modernos frequentemente precisam processar eventos financeiros vindos de múltiplas origens (ERP, sistemas legados, parceiros externos) de forma assíncrona, resiliente e observável. Integrações síncronas diretas tendem a gerar gargalos, acoplamento excessivo e baixa tolerância a falhas.

Este projeto propõe uma **plataforma de processamento assíncrono de eventos financeiros**, baseada em microsserviços, capaz de receber eventos via APIs REST, processá-los por meio de filas, integrar com sistemas corporativos (ex: SAP S/4HANA – mockado) e fornecer rastreabilidade completa ponta a ponta.

O objetivo é demonstrar práticas modernas de arquitetura corporativa utilizando **Java 17, Spring Boot 3, AWS, resiliência, observabilidade e CI/CD**, sem uso de tecnologias depreciadas.

---

## Requirements

### Must Have

* Receber eventos financeiros via API REST padronizada
* Processar eventos de forma assíncrona usando fila
* Persistir eventos e histórico de processamento
* Integrar com sistema externo (SAP mock)
* Implementar mecanismos de resiliência (retry, timeout, circuit breaker)
* Garantir observabilidade com traces, métricas e logs estruturados
* Versionar banco de dados com Flyway
* Pipeline CI com build e testes automatizados

### Should Have

* Dead Letter Queue (DLQ)
* Versionamento de API
* Correlation ID propagado entre serviços
* Testes de integração com containers

### Could Have

* Lambda para processamento batch
* Canary ou rollout controlado via configuração

### Won’t Have (MVP)

* Interface gráfica
* Integração real com SAP produtivo

---

## Method

### Arquitetura Geral

* Arquitetura orientada a microsserviços
* Comunicação assíncrona via AWS SQS
* Separação clara entre ingestão, processamento e integração externa
* APIs REST síncronas apenas na borda (Facade)

### Diagrama de Componentes

```mermaid
graph LR
   subgraph Client [Client]
      API_Consumer[API Consumer]
   end

   subgraph event-ingestor [event-ingestor]
      REST_Controller[REST Controller]
      Validation[Validation]
      Event_Publisher[Event Publisher]
   end

   subgraph AWS [AWS]
      SQS_Queue[(SQS Queue)]
      SQS_DLQ[(SQS DLQ)]
   end

   subgraph event-processor [event-processor]
      SQS_Listener[SQS Listener]
      Business_Processor[Business Processor]
      SAP_Client[SAP Client]
   end

   subgraph External [External]
      SAP_Adapter_Mock[SAP Adapter Mock]
   end

%% Fluxo de conexões
   API_Consumer --> REST_Controller
   REST_Controller --> Event_Publisher
   Event_Publisher --> SQS_Queue
   SQS_Queue --> SQS_Listener
   SQS_Listener --> Business_Processor
   Business_Processor --> SAP_Client
   SAP_Client --> SAP_Adapter_Mock
```

### Fluxo de Sequência com Falha

```mermaid
sequenceDiagram
    participant Client
    participant Ingestor as event-ingestor
    participant DB as Database
    participant SQS
    participant Processor as event-processor
    participant SAP
    participant DLQ as SQS DLQ

    Client->>Ingestor: POST /v1/events
    Ingestor->>DB: save event (RECEIVED)
    Ingestor->>SQS: publish message
    SQS->>Processor: consume message
    Processor->>SAP: send event
    SAP-->>Processor: timeout / error
    
    Note over Processor: Mecanismo de Resiliência
    
    Processor->>Processor: retry (Resilience4j)
    Processor->>DB: update status PENDING_RETRY
    Processor->>DLQ: after max retries
```

### Microsserviços

1. **event-ingestor**

    * API REST (Facade)
    * Validação de contrato
    * Persistência inicial
    * Publicação na fila

2. **event-processor**

    * Consumo SQS
    * Processamento idempotente
    * Resiliência com Resilience4j
    * Atualização de status e logs

3. **sap-adapter (mock)**

    * API REST simulando SAP S/4HANA
    * Configuração de falhas para testes

### Contrato REST

**POST /v1/events**

Headers obrigatórios:

* `X-Correlation-Id`

Payload:

```json
{
  "eventType": "INVOICE_CREATED",
  "externalId": "SAP-123456",
  "amount": 1500.75,
  "currency": "BRL",
  "occurredAt": "2026-01-02T10:15:30Z"
}
```

Resposta:

```json
{
  "eventId": "uuid",
  "status": "RECEIVED"
}
```

### Banco de Dados (PostgreSQL)

#### financial_event

* id (UUID, PK)
* event_type (VARCHAR)
* external_id (VARCHAR)
* payload (JSONB)
* status (VARCHAR)
* correlation_id (VARCHAR)
* created_at (TIMESTAMP)

#### event_processing_log

* id (UUID, PK)
* event_id (UUID, FK)
* step (VARCHAR)
* status (VARCHAR)
* error_message (TEXT)
* created_at (TIMESTAMP)

### Versionamento

* APIs versionadas via URL (`/v1`)
* Banco versionado via Flyway

### Rollout e Evolução

* Suporte a dual-run por configuração
* Novo consumidor pode ser adicionado sem impacto

---

## Implementation

### Estrutura do Repositório

```
financial-events-platform/
├── event-ingestor/
├── event-processor/
├── sap-adapter-mock/
├── docker-compose.yml
├── README.md
└── .github/workflows/ci.yml
```

### Como Rodar Localmente

Pré-requisitos:

* Java 17
* Docker + Docker Compose

Passos:

1. Subir dependências:

   ```bash
   docker-compose up -d
   ```
2. Iniciar os serviços Spring Boot
3. Enviar evento de teste via API

### Testes

* Testes unitários com JUnit 5
* Testes de integração com Testcontainers
* Cenários de falha simulando indisponibilidade do SAP Adapter

### Observabilidade Local

* Traces e métricas exportadas via OpenTelemetry OTLP
* Logs estruturados em JSON
* Correlation-Id propagado ponta a ponta

### Pipeline CI/CD

Pipeline executa:

* Build Maven
* Testes automatizados
* Análise de cobertura
* Build de imagem Docker

---

## Milestones

* M1: API REST e contratos definidos
* M2: Persistência e Flyway funcionando
* M3: Fila SQS integrada
* M4: Processamento resiliente
* M5: Observabilidade completa
* M6: Testes e CI/CD

---

## Gathering Results

A validação do projeto será feita através de:

* Processamento bem-sucedido de eventos
* Simulação de falhas no SAP Adapter
* Análise de métricas P95/P99
* Verificação de traces distribuídos
* Execução bem-sucedida do pipeline CI

O sistema será considerado aderente se mantiver estabilidade sob falhas externas, com rastreabilidade completa dos eventos.

---