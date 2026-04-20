# 🏦 Digital Bank API - Ecossistema de Pagamentos

Este repositório contém uma solução completa de Core Bancário focada em **alta concorrência, consistência eventual e resiliência**. O projeto foi expandido para incluir um ecossistema de notificações em tempo real.

---

## ▶️ Como Executar o Ecossistema

O projeto agora é composto por dois serviços que trabalham em conjunto.

### 1. Infraestrutura (PostgreSQL & Redis)
Ambos os serviços dependem da infraestrutura Docker. Na raiz do projeto:
```bash
docker-compose up -d
```

### 2. Serviço Principal: Bank API
Responsável pelo processamento das transações.
- **Porta:** 8080
- **Execução:**
  ```bash
  ./mvnw spring-boot:run
  ```
- **Documentação (Swagger):** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### 3. Simulador de Notificações: Webhook Receiver
Simula dispositivos móveis recebendo notificações via Webhook em tempo real.
- **Porta:** 8081
- **Execução:** No Windows:
  ```powershell
  cd notification-receiver
  ..\mvnw spring-boot:run
  ```
- **Interface Visual:** [http://localhost:8081/index.html](http://localhost:8081/index.html)

### 4. Testes via Postman
Disponibilizamos uma collection com todos os cenários prontos para uso em `docs/Bank_Digital_API.postman_collection.json`. Basta importar no seu Postman para validar os fluxos de sucesso e erro.

---

## 🧩 Decisões de Arquitetura e Engenharia

### 1. Arquitetura Hexagonal (Clean Architecture)
O domínio (`domain`) é o coração do sistema, isolado de frameworks e detalhes de infraestrutura. A comunicação é feita via **Ports (Interfaces)** e **Adapters**, facilitando a troca de tecnologias (ex: trocar JPA por JDBC ou Webhook por SQS) sem tocar na regra de negócio.

### 2. Sincronização de Estado (Optimistic + Pessimistic Locking)
- **Pessimistic Lock (`SELECT FOR UPDATE`)**: Utilizado para garantir que o saldo de uma conta seja alterado por apenas uma thread por vez, evitando *Race Conditions*.
- **Optimistic Lock (`@Version`)**: Implementado para garantir que o estado da entidade JPA esteja sempre sincronizado com o Domínio, prevenindo sobrescritas acidentais em fluxos de longa duração ou concorrência de rede.

### 3. Prevenção de Deadlocks (Lexicographical Ordering)
Para evitar o clássico problema onde a Thread A bloqueia Conta 1 e aguarda Conta 2, enquanto a Thread B bloqueia Conta 2 e aguarda Conta 1, implementamos uma ordenação determinística por UUID. As contas são sempre bloqueadas na mesma ordem lexicográfica, eliminando a possibilidade de ciclos de espera.

### 4. Notificações Desacopladas (Event-Driven)
As notificações de transferência não são enviadas dentro da transação do banco de dados. 
- Usamos `ApplicationEventPublisher` para publicar um evento de domínio.
- Um listener configurado com `@TransactionalEventListener(phase = AFTER_COMMIT)` processa o envio apenas se a transação for concluída com sucesso. Isso libera a conexão com o banco de dados muito mais rápido e evita notificações de transações que sofreram rollback.

### 5. Webhooks e Real-Time (SSE)
O sistema Receptor utiliza **Server-Sent Events (SSE)** para "empurrar" notificações para a interface web de forma leve e instantânea, simulando o comportamento de um Push Notification de smartphone sem necessidade de WebSockets complexos ou Polling.


![img.png](img.png)


---

## 🔐 Acesso ao Banco de Dados (Local)

Caso deseje verificar os dados diretamente no PostgreSQL:

- **Host:** `localhost`
- **Porta:** `5432`
- **Database:** `bank_db`
- **Usuário:** `admin`
- **Senha:** `adminpassword`
- **Principais Tabelas:** `conta` (saldos), `transferencia` (histórico).

---

## 🛠 Tecnologias Utilizadas
- **Java 25** (Project Loom / Virtual Threads)
- **Spring Boot 4.x / Spring Framework 7**
- **PostgreSQL 16** (Persistência)
- **Redis 7** (Idempotência distribuída)
- **SpringDoc OpenAPI (Swagger)** (Documentação)
- **Flyway** (Migrations)

---

## ✅ Considerações Finais

Este projeto é uma demonstração técnica de arquitetura e consistência. Em um ambiente produtivo de escala bancária, as seguintes evoluções seriam aplicadas:

1. **Mensageria Distribuída (Kafka)**: Substituiríamos o Webhook direto ou Eventos de Memória pelo **Apache Kafka**. Isso permitiria uma arquitetura puramente orientada a eventos (Pub/Sub), onde diversos microsserviços poderiam consumir notificações, gerar comprovantes ou alimentar o Data Lake de forma resiliente.
2. **Lock Distribuído (Redis/Redlock)**: Embora o lock pessimista no banco seja robusto, em cenários de múltiplos clusters e replicação de escrita, o uso do **Redis para Distributed Locking** garantiria que apenas uma instância da aplicação processasse uma transação crítica por vez, aliviando o banco de dados.
3. **Ecossistema Spring Cloud**: Utilizaríamos o **Spring Cloud Config, Discovery e Gateway** para gerenciar a topologia dos serviços, balanceamento de carga e resiliência (Circuit Breakers).
4. **Observabilidade 360°**:
   - **Logs e Traces**: Integração com **ELK Stack** (Elasticsearch, Logstash, Kibana) ou CloudWatch, utilizando **OpenTelemetry** para rastreabilidade de ponta a ponta (Distributed Tracing).
   - **Métricas**: Exposição de métricas via **Prometheus** e visualização em dashboards do **Grafana** ou **Datadog**.
   - **Alertas**: Configuração de alertas para monitorar latência de transações, saúde das Virtual Threads e taxas de sucesso de liquidação.