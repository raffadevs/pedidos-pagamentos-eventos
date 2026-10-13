# pedidos-pagamentos-eventos

O núcleo de um e-commerce em microsserviços que conversam por eventos: pedido, estoque, pagamento (PIX simulado) e notificação, cada um com seu próprio banco. O valor do projeto está em manter os dados consistentes quando cada serviço tem seu próprio banco e falhas acontecem — sem transação distribuída.

## Funcionalidades

- Quatro serviços independentes (`pedido`, `estoque`, `pagamento`, `notificacao`), cada um com seu próprio banco PostgreSQL
- Comunicação por eventos via RabbitMQ (saga **coreografada** — sem orquestrador central)
- **Outbox Pattern**: todo evento é gravado na mesma transação local do dado que o originou; um publicador agendado lê a tabela e envia à fila, então dado e evento nunca divergem
- **Consumidores idempotentes**: cada evento processado é registrado em `mensagem_processada`, para que o reenvio do broker (garantia "at-least-once") nunca repita um efeito
- Reserva de estoque com decremento atômico condicional e **compensação automática** quando um item do pedido não tem estoque suficiente
- PIX simulado com expiração automática, que cancela o pedido e libera o estoque reservado — sem intervenção manual
- Painel simples: criar pedido, acompanhar status, simular pagamento, ver a linha do tempo de notificações

## A saga

```mermaid
sequenceDiagram
    participant C as Cliente
    participant P as pedido-service
    participant E as estoque-service
    participant G as pagamento-service
    participant N as notificacao-service

    C->>P: POST /api/pedidos
    P->>P: grava Pedido + evento no Outbox (mesma transação)
    P-->>E: evento PedidoCriado
    P-->>N: evento PedidoCriado

    alt estoque suficiente
        E->>E: reserva itens (UPDATE condicional)
        E-->>P: evento EstoqueReservado
        E-->>G: evento EstoqueReservado
        G->>G: gera cobrança PIX
        G-->>N: evento CobrancaCriada
        C->>G: POST /confirmar (simula webhook do PIX)
        G-->>P: evento PagamentoConfirmado
        G-->>N: evento PagamentoConfirmado
    else item sem estoque
        E->>E: compensa (devolve) itens já reservados nesta tentativa
        E-->>P: evento EstoqueIndisponivel
        E-->>N: evento EstoqueIndisponivel
    end

    opt PIX não pago a tempo
        G->>G: scheduler marca cobrança EXPIRADA
        G-->>P: evento PagamentoExpirado
        G-->>E: evento PagamentoExpirado
        G-->>N: evento PagamentoExpirado
        E->>E: libera estoque reservado
    end
```

Cada seta de evento é, na verdade, duas etapas: o serviço de origem grava o evento numa tabela `outbox` dentro da MESMA transação que grava a mudança de negócio, e um publicador agendado (a cada poucos segundos) lê essa tabela e envia à fila RabbitMQ. Isso é o Outbox Pattern: elimina a janela em que o dado é salvo mas o evento se perde (ou vice-versa), sem precisar de uma transação distribuída entre o banco e o broker.

## Arquitetura

```mermaid
flowchart TB
    Frontend[Vue 3 painel] -->|HTTP direto, sem gateway| P[pedido-service]
    Frontend --> E[estoque-service]
    Frontend --> G[pagamento-service]
    Frontend --> N[notificacao-service]

    P <-->|eventos| RMQ[(RabbitMQ)]
    E <-->|eventos| RMQ
    G <-->|eventos| RMQ
    N <-->|eventos| RMQ

    P --> PDB[(postgres: pedido)]
    E --> EDB[(postgres: estoque)]
    G --> GDB[(postgres: pagamento)]
    N --> NDB[(postgres: notificacao)]
```

## Stack

| Peça | Tecnologia |
| --- | --- |
| Serviços | Spring Boot 3, Java 21, Spring Data JPA, Spring AMQP |
| Mensageria | RabbitMQ (exchange de tópico `pedidos.eventos`, uma fila durável por evento consumido em cada serviço) |
| Banco | PostgreSQL 16 + Flyway (um banco lógico por serviço) |
| Frontend | Vue 3, Vite, TypeScript, Tailwind CSS |
| Documentação da API | springdoc-openapi por serviço (Swagger em `/swagger-ui.html`) |
| Testes | JUnit 5, Testcontainers (Postgres + RabbitMQ), Vitest |
| Infra | Docker Compose, GitHub Actions (matriz de build por serviço) |

> Estrutura de monorepo: `servicos/<nome>-service/` para cada microsserviço (em vez de um único `backend/`), como pede um projeto de múltiplos serviços de verdade.

## Como rodar

Pré-requisitos: Docker e Docker Compose.

```bash
cp .env.example .env
docker compose up --build
```

- Painel: http://localhost:8093
- APIs: pedido `:8073`, estoque `:8074`, pagamento `:8075`, notificação `:8076` — cada uma com Swagger em `/swagger-ui.html`
- RabbitMQ (interface de administração): http://localhost:15673 (usuário/senha padrão `guest`/`guest`)

As portas expostas no host podem ser ajustadas no `.env` caso já estejam em uso.

### Rodando os testes

Cada serviço é um projeto Maven independente:

```bash
cd servicos/pedido-service   # ou estoque-service, pagamento-service, notificacao-service
mvn verify                   # testes unitários + integração (Testcontainers: Postgres + RabbitMQ)
```

```bash
cd frontend
npm ci
npm run test
npm run build
```

## Decisões técnicas

- **Saga coreografada, não orquestrada**: nenhum serviço central decide "o que vem depois" — cada serviço reage a eventos e publica os seus. Isso evita um quinto componente (o orquestrador) e mantém cada serviço implantável de forma independente, ao custo de a lógica da saga ficar espalhada entre os quatro serviços em vez de centralizada num só lugar — uma troca deliberada para este porte de projeto.
- **Compensação dentro da própria transação, quando possível**: em `estoque-service`, se o segundo item de um pedido não tem estoque suficiente, o primeiro item (já decrementado) é devolvido na mesma transação local, antes mesmo de publicar `EstoqueIndisponivel` — uma mini-saga interna ao serviço, mais simples do que coordenar um rollback entre transações.
- **Decremento atômico via UPDATE condicional**, não `SELECT ... FOR UPDATE`: `UPDATE produto SET quantidade = quantidade - :qtd WHERE id = :id AND quantidade >= :qtd` deixa o próprio banco decidir, numa única instrução, se há estoque — duas reservas concorrentes para o último item nunca decrementam as duas.
- **Idempotência via tabela, não via biblioteca**: `mensagem_processada (id_mensagem, consumidor)` é checada no início de cada consumidor, dentro da mesma transação que aplica o efeito. RabbitMQ garante "at-least-once" (pode reentregar), e esta tabela fecha a lacuna até "exactly-once" do ponto de vista do efeito de negócio.
- **Um Postgres, quatro bancos lógicos**: por economia de recursos no ambiente de demonstração, as quatro bases rodam numa única instância (ver `infra/postgres-init/`), mas são bancos logicamente isolados — nenhum serviço tem acesso de schema a outro. Em produção, seriam instâncias físicas separadas.
- **Sem API Gateway nesta versão**: o frontend fala diretamente com os quatro serviços (listado no roadmap como evolução). Para o escopo de MVP, isso é suficiente e evita um quinto componente de infraestrutura.

### O que este projeto demonstra

Saga, Outbox e idempotência — os três temas mais cobrados em entrevista de arquitetura de sistemas distribuídos — funcionando de ponta a ponta, com testes de integração contra um RabbitMQ real (Testcontainers), não mocks.

## Roteiro (próximas evoluções)

- [ ] Fila de mensagens com erro (dead letter) e reprocessamento pelo painel
- [ ] Rastreamento distribuído com OpenTelemetry e painéis no Grafana
- [ ] API Gateway com autenticação
- [ ] Teste de carga com k6 e resultados no README
