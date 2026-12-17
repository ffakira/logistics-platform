# Siscomex Integration Service

Serviço responsável pela integração entre a plataforma logística e o Portal Único Siscomex.

O `siscomex-integration-service` centraliza as operações de comunicação com as APIs do Siscomex, mantém os registros locais de declarações aduaneiras e recebe notificações HTTP relacionadas ao ciclo de vida de DUIMPs.

## Responsabilidades

- Registrar e consultar declarações aduaneiras na plataforma.
- Consultar declarações e modelos de DUIMP no Siscomex.
- Criar, atualizar e excluir rascunhos de DUIMP e seus itens.
- Solicitar registro e retificação de DUIMP.
- Consultar diagnósticos e valores calculados.
- Consultar informações do E-Docex.
- Consultar e exportar dados do Catálogo de Produtos (CATP).
- Receber notificações de situação de DUIMP enviadas pelo Siscomex.
- Persistir o histórico de consultas e notificações recebidas.
- Manter o status local das declarações a partir das consultas e notificações.

O serviço é proprietário dos dados persistidos no schema `customs`. Outros serviços devem acessar essas informações por meio da API HTTP, sem consultar diretamente suas tabelas.

## Arquitetura

O projeto utiliza uma organização baseada em Ports and Adapters (arquitetura hexagonal), separando a apresentação HTTP, os casos de uso, o domínio e as integrações externas.

```mermaid
flowchart TB
    Client["API Clients"]
    Import["Import Management Service"]
    Siscomex["Portal Único Siscomex"]
    DB[("PostgreSQL<br/>customs schema")]

    subgraph Service["Siscomex Integration Service"]
        HTTP["Presentation<br/>HTTP Controllers"]
        App["Application<br/>Use Cases and Services"]
        Domain["Domain<br/>Models and Rules"]
        Adapters["Infrastructure<br/>Adapters and Clients"]
        Persistence["Persistence<br/>JPA Repositories"]
        Security["Security<br/>OAuth2 Resource Server"]
    end

    Client --> HTTP
    Import -->|"HTTP / JWT"| HTTP
    Siscomex -->|"HTTP Webhook"| HTTP

    HTTP --> App
    HTTP --> Security
    App --> Domain
    App --> Adapters
    App --> Persistence
    Adapters -->|"Authenticated HTTP"| Siscomex
    Persistence --> DB
```

### Camadas

| Camada | Pacote | Responsabilidade |
|---|---|---|
| Presentation | `presentation.http` | Controllers, DTOs e tratamento de exceções HTTP |
| Application | `application` | Casos de uso, serviços de aplicação e portas |
| Domain | `domain` | Modelos de domínio, enums e regras de transição |
| Infrastructure | `infrastructure` | Clientes Siscomex, autenticação, segurança e persistência |

### Portas de aplicação

As interfaces em `application.port.in` representam os casos de uso disponibilizados à camada de apresentação.

As interfaces em `application.port.out` representam as dependências externas necessárias aos casos de uso, como:

- `SiscomexDuimpPort`
- `SiscomexCatpPort`
- `CustomsDeclarationRepository`
- `CustomsDeclarationConsultationRepository`

Os adapters de infraestrutura implementam essas dependências.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java | Linguagem da aplicação |
| Spring Boot | Framework principal |
| Spring Web MVC | API HTTP |
| Spring RestClient | Comunicação com o Siscomex |
| Spring Security | Autenticação e autorização |
| OAuth2 Resource Server | Validação de JWT |
| Spring Data JPA | Persistência |
| PostgreSQL | Banco de dados |
| Flyway | Migrações de banco de dados |
| Spring Cloud Config | Configuração centralizada, quando disponível |
| Eureka Client | Registro e descoberta de serviços, conforme configuração do ambiente |
| Testcontainers | Testes de integração com PostgreSQL |

As versões efetivas das dependências são gerenciadas pelo POM pai da plataforma.

## Integração com o Siscomex

A comunicação com o Portal Único é realizada por HTTP, utilizando `RestClient`.

O serviço possui clientes autenticados para os perfis `IMPEXP` e `DEPOSIT`.

### Autenticação

A autenticação é centralizada em `SiscomexTokenProvider`.

O provedor mantém tokens em memória, separados por perfil, e utiliza sincronização por perfil para evitar autenticações concorrentes desnecessárias.

O token é considerado válido até 30 segundos antes do horário de expiração.

O `SiscomexAuthenticationInterceptor` adiciona os headers de autenticação às requisições:

- `Authorization`
- `X-CSRF-Token`, quando disponível.

As respostas também podem atualizar os metadados do token por meio dos headers `X-CSRF-Token` e `X-CSRF-Expiration`.

```mermaid
sequenceDiagram
    participant UseCase as Application Use Case
    participant Client as Siscomex RestClient
    participant Interceptor as Authentication Interceptor
    participant Provider as Token Provider
    participant Auth as Siscomex Authentication API
    participant API as Siscomex API

    UseCase->>Client: Execute operation
    Client->>Interceptor: Intercept request
    Interceptor->>Provider: getToken(role)

    alt Token valid
        Provider-->>Interceptor: Cached token
    else Token missing or expired
        Provider->>Auth: Authenticate(role)
        Auth-->>Provider: Token and expiration
        Provider-->>Interceptor: New token
    end

    Interceptor->>API: HTTP request with Authorization
    API-->>Interceptor: HTTP response and headers
    Interceptor->>Provider: Update token metadata
    Interceptor-->>Client: Response
    Client-->>UseCase: Result
```

Os tokens são mantidos em memória. Portanto, uma reinicialização da aplicação exige uma nova autenticação quando uma operação Siscomex for executada.

## API HTTP

Os endpoints abaixo são definidos pelos controllers do serviço.

Os endpoints de integração com o Siscomex retornam os payloads JSON recebidos da API externa, salvo quando indicado de outra forma.

### Declarações aduaneiras locais

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/api/customs-declarations` | Registra uma declaração local |
| `GET` | `/api/customs-declarations/{id}` | Consulta uma declaração local pelo UUID |
| `GET` | `/api/customs-declarations/{id}/consult?version={version}` | Consulta a declaração no Siscomex |

O registro local aceita os tipos definidos em `DeclarationType`:

- `DUIMP`
- `DU_E`

Exemplo de registro:

```http
POST /api/customs-declarations
Content-Type: application/json
```

```json
{
  "type": "DUIMP",
  "declarationNumber": "26BR00000000001"
}
```

A resposta de criação utiliza HTTP `201 Created`.

A consulta local recupera os dados persistidos no PostgreSQL. Ela não realiza uma nova chamada ao Siscomex.

A consulta externa exige uma declaração local existente e do tipo `DUIMP`. O resultado da consulta é persistido em `customs_declaration_consultations`, mantendo o payload retornado e a versão consultada.

### Modelos de DUIMP

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/api/customs-declarations/siscomex/model` | Consulta o modelo geral da DUIMP |
| `GET` | `/api/customs-declarations/siscomex/model/items` | Consulta o modelo de itens |
| `GET` | `/api/customs-declarations/siscomex/model/registration` | Consulta o modelo de registro |

Parâmetros:

| Parâmetro | Endpoints | Descrição |
|---|---|---|
| `number` | Todos | Número da DUIMP |
| `version` | Todos | Versão da DUIMP |
| `initialItem` | Modelo de itens | Posição inicial dos itens |
| `pageSize` | Modelo de itens | Quantidade de itens solicitados |

### Consulta de DUIMP

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/api/customs-declarations/siscomex/{number}/{version}` | Consulta uma DUIMP registrada |
| `GET` | `/api/customs-declarations/siscomex/{number}/{version}/calculated-values` | Consulta os valores calculados da DUIMP |
| `GET` | `/api/customs-declarations/siscomex/{number}/{version}/items` | Consulta os itens da DUIMP |
| `GET` | `/api/customs-declarations/siscomex/{number}/{version}/items/{itemNumber}` | Consulta um item específico |
| `GET` | `/api/customs-declarations/siscomex/{number}/{version}/items/{itemNumber}/calculated-values` | Consulta os valores calculados de um item |

Na consulta paginada de itens, os valores padrão são:

| Parâmetro | Valor padrão |
|---|---:|
| `initialItem` | `1` |
| `pageSize` | `100` |

### Criação e manutenção de DUIMP

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/api/customs-declarations/siscomex/duimp` | Cria um rascunho de DUIMP |
| `PUT` | `/api/customs-declarations/siscomex/{number}/{version}` | Atualiza uma DUIMP |
| `DELETE` | `/api/customs-declarations/siscomex/{number}/{version}` | Exclui uma DUIMP |
| `POST` | `/api/customs-declarations/siscomex/{number}/{version}/items` | Adiciona itens |
| `PUT` | `/api/customs-declarations/siscomex/{number}/{version}/items` | Atualiza itens |
| `DELETE` | `/api/customs-declarations/siscomex/{number}/{version}/items/{itemNumber}` | Exclui um item |

As operações que recebem dados de criação ou atualização esperam um corpo JSON.

A criação de rascunho retorna HTTP `201 Created`. As demais operações seguem os status definidos pelos respectivos controllers.

### Retificação e registro

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/api/customs-declarations/siscomex/{number}/{version}` | Solicita a criação de uma retificação |
| `POST` | `/api/customs-declarations/siscomex/{number}/{version}/registration` | Solicita o registro da DUIMP |

A solicitação de registro retorna HTTP `202 Accepted`.

### Diagnósticos

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/api/customs-declarations/siscomex/{number}/{version}/diagnostics` | Solicita diagnósticos |
| `GET` | `/api/customs-declarations/siscomex/{number}/{version}/diagnostics` | Consulta diagnósticos |
| `POST` | `/api/customs-declarations/siscomex/{number}/{version}/diagnostics/unlock` | Desbloqueia diagnósticos |

### E-Docex

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/api/customs-declarations/siscomex/edocex/operations/{operationType}/document-types` | Consulta os tipos de documentos de uma operação |
| `GET` | `/api/customs-declarations/siscomex/edocex/document-types/{documentTypeId}/keywords` | Consulta as palavras-chave de um tipo de documento |

### CATP: Catálogo de Produtos

O serviço também disponibiliza operações para consulta e exportação de informações do Catálogo de Produtos.

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/api/siscomex/catp/products` | Pesquisa produtos |
| `GET` | `/api/siscomex/catp/products/{root}/{code}/{version}` | Consulta uma versão de produto |
| `GET` | `/api/siscomex/catp/products/{root}/export` | Exporta produtos em ZIP |
| `GET` | `/api/siscomex/catp/foreign-operators` | Pesquisa operadores estrangeiros |
| `GET` | `/api/siscomex/catp/foreign-operators/{root}/{countryCode}/{code}/{version}` | Consulta uma versão de operador estrangeiro |
| `GET` | `/api/siscomex/catp/foreign-operators/{root}/export` | Exporta operadores estrangeiros em ZIP |
| `GET` | `/api/siscomex/catp/manufacturers/{root}/export` | Exporta associações de fabricantes em ZIP |

As pesquisas recebem `cpfCnpjRaiz` e encaminham os demais parâmetros de consulta à camada de aplicação.

Nas operações de exportação, `showDeactivated` controla a inclusão de registros desativados. Seu valor padrão é `false`.

Os endpoints de exportação retornam conteúdo `application/zip`.

## Webhook Siscomex

O serviço recebe notificações de situação de DUIMP por HTTP.

Endpoint:

```http
POST /api/webhooks/siscomex/duimp
```

Tipo de evento suportado:

```text
dimp-situacao-import
```

### Headers

| Header | Obrigatório | Finalidade |
|---|---|---|
| `event-type` | Sim | Identifica o tipo de evento |
| `secret` | Sim | Valida o segredo compartilhado |
| `Content-Type` | Conforme requisição | Identifica o formato do payload |

O endpoint exige que `siscomex.webhook.secret` esteja configurado.

A comparação do segredo utiliza `MessageDigest.isEqual`, evitando uma comparação convencional de strings.

### Estrutura do payload

O processamento espera um objeto JSON com os seguintes campos:

```json
{
  "identificacao": {
    "numero": "26BR00000000001",
    "versao": "1"
  },
  "situacaoDuimp": "REGISTRADA_AGUARDANDO_CANAL",
  "dataEvento": "2026-12-16T12:00:00Z"
}
```

Os valores são ilustrativos. O processamento exige:

- `identificacao.numero`
- `identificacao.versao`
- `situacaoDuimp`
- `dataEvento`

O campo `dataEvento` é validado durante a leitura do payload, mas não é utilizado para ordenar ou reconciliar eventos no serviço atual.

### Processamento

O recebimento é realizado em duas etapas lógicas: persistência da notificação e processamento da notificação persistida.

```mermaid
sequenceDiagram
    participant Siscomex
    participant Controller as Webhook Controller
    participant Receiver as Receive Notification Service
    participant Persistence as Persistence Service
    participant DB as PostgreSQL
    participant Processor as Processing Service
    participant Status as DUIMP Status Service

    Siscomex->>Controller: POST /api/webhooks/siscomex/duimp
    Controller->>Controller: Validate secret, event type and JSON

    alt Invalid configuration or request
        Controller-->>Siscomex: 503 / 401 / 400
    else Valid request
        Controller->>Receiver: receive(eventType, payload)
        Receiver->>Receiver: Calculate SHA-256 hash
        Receiver->>Persistence: persist(eventType, hash, payload)
        Persistence->>DB: INSERT ON CONFLICT DO NOTHING

        alt New notification
            DB-->>Persistence: Inserted
        else Existing event hash
            DB-->>Persistence: Existing notification ID
        end

        Persistence-->>Receiver: Notification ID
        Receiver->>Processor: process(notificationId)
        Processor->>DB: SELECT notification FOR UPDATE

        alt Already processed
            Processor-->>Receiver: false
        else Not processed
            Processor->>Processor: Validate event and payload
            Processor->>Status: Apply DUIMP status
            Status->>DB: Update declaration
            Processor->>DB: Mark notification PROCESSED
            Processor-->>Receiver: true
        end

        Receiver-->>Controller: accepted / duplicate
        Controller-->>Siscomex: 202 Accepted
    end
```

O processamento ocorre durante a própria chamada HTTP. O endpoint não representa um consumidor assíncrono de uma fila.

### Deduplicação

O serviço calcula um hash SHA-256 a partir da concatenação:

```text
event-type + "\n" + payload
```

O hash é persistido em `event_hash`, que possui uma constraint de unicidade no PostgreSQL.

Quando uma notificação com o mesmo hash já existe, o serviço recupera o registro existente.

O processamento utiliza bloqueio pessimista (`PESSIMISTIC_WRITE`) para serializar o acesso ao registro da notificação.

Se o registro já estiver com status `PROCESSED`, ele não será processado novamente.

A deduplicação utiliza o conteúdo recebido. Payloads JSON semanticamente equivalentes, mas serializados de forma diferente, podem produzir hashes diferentes.

### Respostas HTTP

| Status | Condição |
|---|---|
| `202 Accepted` | Notificação aceita ou já existente |
| `400 Bad Request` | Tipo de evento não suportado ou JSON inválido |
| `401 Unauthorized` | Segredo ausente ou inválido |
| `503 Service Unavailable` | Segredo do webhook não configurado |

Corpo da resposta de sucesso:

```text
QUEUED
```

Ou, quando o registro já estava processado:

```text
DUPLICATE
```

O `202 Accepted` não deve ser interpretado como uma confirmação de processamento assíncrono. A implementação atual tenta processar a notificação antes de devolver a resposta.

### Falhas de processamento

Se o processamento lançar uma exceção, o serviço tenta registrar a falha na notificação.

Os campos utilizados incluem:

- `dead_lettered_at`
- `failure_reason`

A notificação mantém seu status `RECEIVED` quando ocorre essa falha.

Uma nova requisição com o mesmo hash pode encontrar o registro existente e tentar processá-lo novamente, pois o registro não está marcado como `PROCESSED`.

**Limitação atual:** existem campos de recuperação e contagem de replay no schema, mas não há endpoint ou serviço de aplicação implementado para administrar replays manualmente. Também não há um processo agendado de recuperação identificado no código atual.

## Status de declarações

O domínio mantém os seguintes estados locais:

| Status | Significado |
|---|---|
| `REGISTERED` | Declaração registrada localmente |
| `PROCESSING` | Em processamento |
| `UNDER_REVIEW` | Em análise |
| `CLEARED` | Desembaraçada |
| `REJECTED` | Rejeitada |
| `CANCELLED` | Cancelada |

Os estados `CLEARED`, `REJECTED` e `CANCELLED` são terminais na implementação atual.

### Transições permitidas

```mermaid
stateDiagram-v2
    [*] --> REGISTERED

    REGISTERED --> PROCESSING
    REGISTERED --> UNDER_REVIEW
    REGISTERED --> CLEARED
    REGISTERED --> REJECTED
    REGISTERED --> CANCELLED

    PROCESSING --> UNDER_REVIEW
    PROCESSING --> CLEARED
    PROCESSING --> REJECTED
    PROCESSING --> CANCELLED

    UNDER_REVIEW --> PROCESSING
    UNDER_REVIEW --> CLEARED
    UNDER_REVIEW --> REJECTED
    UNDER_REVIEW --> CANCELLED

    CLEARED --> [*]
    REJECTED --> [*]
    CANCELLED --> [*]
```

As regras são implementadas em `CustomsDeclaration.updateStatus`.

Uma tentativa de transição inválida gera `InvalidDeclarationTransitionException`, que é traduzida para HTTP `409 Conflict`.

### Mapeamento de situações Siscomex

O `SiscomexDuimpStatusMapper` realiza o mapeamento das situações externas para os estados locais.

| Situação Siscomex | Status local |
|---|---|
| `REGISTRADA_AGUARDANDO_CANAL` | `PROCESSING` |
| `EM_CONFERENCIA_SELECIONADA` | `UNDER_REVIEW` |
| `DESEMBARACADA_AGUARDANDO_PENDENCIA_TRIBUTOS_ESTADUAIS` | `CLEARED` |
| `DESEMBARACADA_AGUARDANDO_ENTREGA_CARGA` | `CLEARED` |
| `DESEMBARACADA_CARGA_ENTREGUE` | `CLEARED` |
| `CANCELADA_PELA_ADUANA` | `CANCELLED` |
| `CANCELADA_POR_APURACAO` | `CANCELLED` |

Situações não reconhecidas retornam um resultado de mapeamento vazio.

No processamento de webhook, uma situação desconhecida impede a conclusão do processamento e provoca o registro da falha.

**Observação:** a atualização de status por notificação localiza a declaração pelo tipo `DUIMP` e pelo número da declaração. Embora a versão e a data do evento sejam extraídas do payload, elas não são utilizadas para selecionar a declaração ou ordenar notificações.

## Persistência

O serviço utiliza PostgreSQL e mantém suas tabelas no schema:

```text
customs
```

As migrações estão localizadas em:

```text
src/main/resources/db/migration/
```

### Estrutura de dados

| Tabela | Finalidade |
|---|---|
| `customs.customs_declarations` | Declarações aduaneiras registradas localmente |
| `customs.customs_declaration_consultations` | Histórico de consultas externas |
| `customs.siscomex_webhook_notifications` | Notificações recebidas e seu estado de processamento |
| `customs.outbox_events` | Estrutura criada por migração para eventos de outbox |

Relacionamentos principais:

```mermaid
erDiagram
    CUSTOMS_DECLARATIONS ||--o{ CUSTOMS_DECLARATION_CONSULTATIONS : has

    CUSTOMS_DECLARATIONS {
        uuid id PK
        varchar type
        varchar declaration_number
        varchar status
        timestamptz created_at
        timestamptz updated_at
    }

    CUSTOMS_DECLARATION_CONSULTATIONS {
        uuid id PK
        uuid declaration_id FK
        varchar declaration_version
        text response_payload
        timestamptz consulted_at
    }

    SISCOMEX_WEBHOOK_NOTIFICATIONS {
        uuid id PK
        varchar event_type
        varchar event_hash UK
        text payload
        varchar status
        timestamptz received_at
        timestamptz processed_at
        timestamptz dead_lettered_at
        text failure_reason
        integer replay_count
        timestamptz last_replayed_at
    }

    OUTBOX_EVENTS {
        uuid id PK
        uuid aggregate_id
        varchar topic
        varchar message_key
        text payload
        timestamptz created_at
        timestamptz published_at
        uuid claim_id
        timestamptz claimed_until
    }
```

A tabela `outbox_events` está presente nas migrações, mas não foi identificada uma implementação Java de publicação, consumo ou gerenciamento desses registros no código atual. Sua presença no banco não significa que exista um fluxo de outbox ativo.

### Migrações existentes

| Migração | Alteração |
|---|---|
| `V1` | Criação de declarações aduaneiras |
| `V2` | Criação da tabela de outbox |
| `V3` | Criação do histórico de consultas |
| `V4` | Criação das notificações de webhook |
| `V5` | Adição de campos de claim à outbox |
| `V6` | Adição de campos de recuperação de notificações |

### Diretrizes

- Não altere migrações já aplicadas em ambientes compartilhados.
- Crie uma nova migração para cada alteração estrutural.
- Preserve as constraints de integridade e unicidade.
- Não exponha entidades JPA diretamente nos contratos HTTP.
- Não permita que outros serviços acessem diretamente o schema `customs`.

## Segurança

A aplicação funciona como OAuth2 Resource Server e valida JWTs.

A configuração utiliza:

- Sessões stateless.
- Validação de JWT.
- Authorities derivadas dos scopes.
- Roles derivadas de `realm_access.roles`.
- Autorização por `azp` e authorities específicas.

### Regras de autorização

O `ServiceAuthorization` utiliza os seguintes client IDs:

| Client ID | Permissão |
|---|---|
| `logistics-cli` | Acesso aos endpoints protegidos para usuários |
| `logistics-import-management-service` | Leitura de declarações locais, quando também possui `ROLE_CUSTOM_SERVICES_READ` |

Os endpoints de negócio exigem o client `logistics-cli`, exceto `GET /api/customs-declarations/{id}`, que também permite o client `logistics-import-management-service` com a authority `ROLE_CUSTOM_SERVICES_READ`.

O webhook não exige JWT, mas valida o segredo compartilhado.

Os endpoints `/actuator/health` e seus subpaths são públicos. Os demais endpoints exigem autenticação, salvo regras específicas de método.

## Tratamento de erros

O `UpstreamExceptionHandler` centraliza o tratamento de exceções e utiliza `ProblemDetail` para respostas padronizadas.

### Falhas locais

| Condição | HTTP |
|---|---|
| Declaração não encontrada | `404 Not Found` |
| Transição de status inválida | `409 Conflict` |
| Requisição inválida | `400 Bad Request` |
| Acesso negado | `403 Forbidden` |
| Erro inesperado | `500 Internal Server Error` |

### Falhas de comunicação com o Siscomex

| Condição | HTTP |
|---|---|
| Timeout | `504 Gateway Timeout` |
| Falha de conexão | `502 Bad Gateway` |
| Erro externo `400` | `400 Bad Request` |
| Erro externo `404` | `404 Not Found` |
| Erro externo `409` | `409 Conflict` |
| Erro externo `422` | `422 Unprocessable Entity` |
| Erro externo `429` | `503 Service Unavailable` |
| Outros erros HTTP externos | `502 Bad Gateway` |

Os detalhes internos das exceções não são expostos diretamente aos consumidores.

## Configuração

A aplicação utiliza Spring Boot Configuration Properties.

### Propriedades Siscomex

Prefixo:

```text
siscomex
```

| Propriedade | Descrição |
|---|---|
| `siscomex.base-url` | URL base da API Siscomex |
| `siscomex.client-id` | Identificador do cliente |
| `siscomex.client-secret` | Segredo do cliente |
| `siscomex.webhook.secret` | Segredo compartilhado do webhook |

A URL base deve ser absoluta e utilizar HTTP ou HTTPS.

### Variáveis de ambiente de exemplo

O arquivo `env.example` contém:

```dotenv
SISCOMEX_CLIENT_ID=your-client-id
SISCOMEX_CLIENT_SECRET=your-client-secret
SISCOMEX_WEBHOOK_SECRET=replace-with-a-long-random-secret
```

Os valores reais devem ser fornecidos pelo ambiente de execução ou pela configuração centralizada.

O serviço também possui configuração local em:

```text
src/main/resources/application.properties
```

Atualmente, esse arquivo define a conexão PostgreSQL local e a importação opcional do Config Server.

Não versione credenciais, tokens ou segredos reais.

## Execução local

O projeto possui Maven Wrapper.

Para executar os testes:

```bash
./mvnw test
```

Para gerar o artefato:

```bash
./mvnw clean package
```

Para executar a aplicação:

```bash
./mvnw spring-boot:run
```

A configuração local de banco de dados está definida em `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/logistics
spring.datasource.username=logistics
spring.datasource.password=logistics
```

O PostgreSQL deve estar disponível antes de iniciar a aplicação.

O arquivo de propriedades do serviço não define `server.port`. Na ausência de uma configuração externa, o Spring Boot utiliza a porta padrão `8080`. O ambiente de execução pode sobrescrever esse valor.

O Config Server é importado como opcional:

```properties
spring.config.import=optional:configserver:http://localhost:8888
```

## Health Check

O Spring Boot Actuator está incluído no projeto.

Endpoint de saúde:

```http
GET /actuator/health
```

O endpoint de saúde é liberado pela configuração de segurança.

## Testes

Os testes estão localizados em:

```text
src/test/java/
```

A suíte utiliza JUnit e os módulos de teste do Spring Boot. Testcontainers é utilizado nos testes de integração que precisam de PostgreSQL.

As áreas cobertas pelos testes existentes incluem:

- Regras do domínio de declarações.
- Registro, consulta e criação de rascunhos DUIMP.
- Consulta de DUIMP.
- Autenticação e renovação de tokens Siscomex.
- Clientes DUIMP e CATP.
- Mapeamento de situações Siscomex.
- Binding das propriedades de integração.
- Autorização de serviços.
- Segurança dos controllers.
- Tratamento de exceções externas.
- Concorrência e bloqueio de notificações de webhook.

Execute:

```bash
./mvnw test
```

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/
│   │   └── dev/abacaxi/siscomexintegration/
│   │       ├── application/
│   │       │   ├── configuration/
│   │       │   ├── exception/
│   │       │   ├── model/
│   │       │   ├── port/
│   │       │   │   ├── in/
│   │       │   │   └── out/
│   │       │   └── service/
│   │       ├── domain/
│   │       │   ├── exception/
│   │       │   └── model/
│   │       ├── infrastructure/
│   │       │   ├── persistence/
│   │       │   │   ├── adapter/
│   │       │   │   ├── entity/
│   │       │   │   └── repository/
│   │       │   ├── security/
│   │       │   └── siscomex/
│   │       │       ├── authentication/
│   │       │       ├── catp/
│   │       │       ├── client/
│   │       │       ├── configuration/
│   │       │       └── duimp/
│   │       └── presentation/
│   │           └── http/
│   │               ├── controller/
│   │               ├── dto/
│   │               └── exception/
│   └── resources/
│       ├── db/
│       │   └── migration/
│       └── application.properties
└── test/
    ├── java/
    └── resources/
```

## Limites e pontos de atenção

A documentação deve refletir as funcionalidades implementadas, não apenas as estruturas existentes no banco.

Pontos identificados no código atual:

- Os tokens Siscomex são mantidos em memória e não compartilhados entre instâncias.
- O processamento de webhook ocorre durante a requisição HTTP.
- A deduplicação é baseada no hash do tipo de evento e do payload bruto.
- Os campos de replay existem no banco, mas não há fluxo de replay implementado.
- A tabela `outbox_events` existe nas migrações, mas não há publisher ou consumer correspondente no serviço.
- A data e a versão da notificação são extraídas, mas não participam da ordenação ou seleção da declaração atualizada.
- A aplicação habilita scheduling, mas não há tarefa `@Scheduled` identificada na implementação atual.

Esses pontos devem ser considerados ao evoluir o serviço e seu modelo operacional.

## Documentação externa

- [Portal Único Siscomex](https://portalunico.siscomex.gov.br/)
- [Ambiente de validação Siscomex](https://val.portalunico.siscomex.gov.br/portal/)
- [Documentação das APIs Siscomex](https://docs.portalunico.siscomex.gov.br/)
