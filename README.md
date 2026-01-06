### Visão Geral

Esta aplicação é uma **plataforma de processamento assíncrono de eventos financeiros**, projetada para demonstrar práticas modernas de arquitetura corporativa com foco em **resiliência, observabilidade e integração com sistemas externos**.

O sistema recebe eventos financeiros via API REST, persiste os dados iniciais e realiza o processamento de forma assíncrona utilizando AWS SQS, garantindo desacoplamento e tolerância a falhas.

### Arquitetura

* Microsserviços com Spring Boot 3 e Java 17
* Comunicação assíncrona via AWS SQS
* Integração externa isolada via adapter
* Observabilidade ponta a ponta com OpenTelemetry

### Tecnologias

* Java 17
* Spring Boot 3.2+
* Spring Data JPA
* PostgreSQL
* Flyway
* AWS SQS
* Resilience4j
* OpenTelemetry + Micrometer
* Testcontainers
* GitHub Actions

### Microsserviços

* **event-ingestor**: expõe API REST e publica eventos na fila
* **event-processor**: consome eventos, processa e integra com SAP mock
* **sap-adapter-mock**: simula sistema SAP S/4HANA

### Como Executar Localmente

Pré-requisitos:

* Java 17
* Docker

```bash
# Subir infraestrutura
docker-compose up -d

# Iniciar os serviços
./mvnw spring-boot:run
```

### Enviando um Evento de Teste

```bash
curl -X POST http://localhost:8080/v1/events \
  -H "Content-Type: application/json" \
  -H "X-Correlation-Id: demo-123" \
  -d '{
    "eventType": "INVOICE_CREATED",
    "externalId": "SAP-001",
    "amount": 1500.00,
    "currency": "BRL",
    "occurredAt": "2026-01-02T10:15:30Z"
  }'
```

### Simulando Falhas

* Desligar o serviço `sap-adapter-mock`
* Observar retries, circuit breaker e envio para DLQ
* Verificar status `PENDING_RETRY`

### Observabilidade

* Traces distribuídos via OpenTelemetry
* Métricas de latência e erro
* Logs estruturados com Correlation ID

### Pipeline CI/CD

O pipeline executa:

* Build e testes automatizados
* Testes de integração
* Build de imagens Docker

---