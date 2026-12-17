# Logistics Platform

Plataforma de logística e integração aduaneira desenvolvida com Java e Spring Boot. O projeto explora o gerenciamento de operações de importação, o ciclo de vida de declarações aduaneiras e a integração com o Portal Único Siscomex.

A arquitetura é organizada em serviços com responsabilidades explícitas, regras de negócio isoladas, persistência relacional e comunicação HTTP entre serviços. A infraestrutura utiliza Spring Cloud, descoberta de serviços, configuração centralizada e autenticação baseada em OAuth2 e JWT.

## Arquitetura

### Serviços e infraestrutura

| Componente | Responsabilidade |
|---|---|
| `api-gateway` | Ponto de entrada HTTP, roteamento e validação de JWT |
| `import-management-service` | Gerenciamento de operações de importação, itens, validações e associação com declarações aduaneiras |
| `siscomex-integration-service` | Integração com o Siscomex, gerenciamento local de declarações, operações DUIMP e recebimento de notificações |
| `discovery-server` | Registro e descoberta de serviços utilizando Netflix Eureka |
| `config-server` | Distribuição centralizada de configurações com Spring Cloud Config |
| `keycloak` | Gerenciamento de identidade, autenticação e emissão de tokens |
| `postgres` | Persistência dos dados da aplicação |
| `keycloak-postgres` | Persistência dedicada ao Keycloak |

### Visão geral

```mermaid
flowchart TB
    Client[Cliente HTTP]

    subgraph Edge["Camada de entrada e identidade"]
        Gateway[API Gateway]
        Keycloak[Keycloak]
    end

    subgraph Business["Serviços de negócio"]
        Import[Import Management Service]
        Siscomex[Siscomex Integration Service]
    end

    subgraph Infrastructure["Infraestrutura"]
        Eureka[Discovery Server]
        Config[Config Server]
        DB[(PostgreSQL)]
        KeyDB[(Keycloak PostgreSQL)]
    end

    Portal[Siscomex Portal Único]

    Client --> Gateway
    Client -. Autenticação .-> Keycloak
    Gateway -. Validação JWT .-> Keycloak

    Gateway --> Import
    Gateway --> Siscomex

    Import -->|Consulta HTTP de declaração| Siscomex
    Siscomex -->|API externa| Portal
    Portal -->|Webhook de notificação| Siscomex

    Import --> DB
    Siscomex --> DB
    Keycloak --> KeyDB

    Gateway -. Descoberta .-> Eureka
    Import -. Registro .-> Eureka
    Siscomex -. Registro .-> Eureka

    Gateway -. Configuração .-> Config
    Import -. Configuração .-> Config
    Siscomex -. Configuração .-> Config
```

Os serviços de negócio são implantáveis independentemente e mantêm suas próprias responsabilidades.

Atualmente, ambos utilizam a mesma instância PostgreSQL, mas possuem limites de persistência distintos. O `import-management-service` administra os dados de importação, enquanto o `siscomex-integration-service` administra os dados aduaneiros no schema `customs`.

Um serviço não deve consultar ou modificar diretamente as tabelas pertencentes a outro serviço. A comunicação entre eles ocorre por meio de APIs HTTP.

### Limites de responsabilidade

**Import Management Service**

Responsável pelas operações de importação, itens, estados das operações, validações, informações de remessa e associação entre operações e declarações aduaneiras.

**Siscomex Integration Service**

Responsável pela integração com o Portal Único Siscomex, operações relacionadas à DUIMP, modelos e diagnósticos, consultas externas, registro local de declarações e recebimento de notificações.

**API Gateway**

Centraliza o acesso HTTP externo, encaminha as requisições para os serviços registrados no Eureka e valida os tokens JWT emitidos pelo Keycloak.

**Serviços de infraestrutura**

Eureka, Config Server e Keycloak fornecem capacidades compartilhadas sem assumir responsabilidades do domínio de negócio.

## Stack tecnológica

| Área | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.2.0 |
| Sistemas distribuídos | Spring Cloud 2026.0.0 |
| API Gateway | Spring Cloud Gateway WebFlux |
| Descoberta de serviços | Netflix Eureka |
| Configuração centralizada | Spring Cloud Config |
| Identidade e acesso | Keycloak 26.7.5 |
| Autenticação | OAuth2 e JWT |
| APIs HTTP | Spring MVC e WebFlux |
| Persistência | Spring Data JPA e Hibernate |
| Banco de dados | PostgreSQL 18 |
| Migrações | Flyway |
| Validação | Jakarta Validation |
| Build | Maven |
| Contêineres | Docker |
| Orquestração local | Docker Compose |
| Monitoramento | Spring Boot Actuator |
| Testes | JUnit, Mockito, Spring Test e Testcontainers |
| Automação | GitHub Actions, CodeQL e Dependabot |

## Estrutura do repositório

```text
logistics-platform/
├── api-gateway/
├── config-repo/
├── config-server/
├── discovery-server/
├── import-management-service/
├── siscomex-integration-service/
├── keycloak/
│   └── realm-import/
├── docs/
│   ├── persistence.md
│   └── roadmap/
│       └── integrations.md
├── .github/
│   ├── dependabot.yml
│   └── workflows/
│       ├── ci.yml
│       └── security.yml
├── .env.example
├── Dockerfile
├── compose.yml
├── pom.xml
└── README.md
```

Cada aplicação Spring Boot possui seu próprio projeto Maven. O `pom.xml` da raiz organiza os módulos e centraliza as versões compartilhadas.

O Dockerfile da raiz é reutilizado na construção das aplicações Java.

## Acesso às APIs

O API Gateway é o ponto de entrada HTTP externo e utiliza a porta `8080`.

| Componente | Endereço local | Exposição |
|---|---|---|
| API Gateway | `http://localhost:8080` | Host |
| Keycloak | `http://localhost:8180` | Host, limitado ao loopback |
| Discovery Server | `http://localhost:8761` | Host |
| Config Server | `http://localhost:8888` | Host |
| PostgreSQL | `localhost:5432` | Host |
| Import Management Service | `import-management-service:8081` | Rede interna do Compose |
| Siscomex Integration Service | `siscomex-integration-service:8082` | Rede interna do Compose |
| Keycloak PostgreSQL | `keycloak-postgres:5432` | Rede interna do Compose |

Os serviços de negócio não publicam suas portas HTTP diretamente no host quando executados pelo Docker Compose. O acesso externo deve passar pelo API Gateway.

As portas `8081` e `8082` podem ser utilizadas diretamente quando os respectivos serviços forem executados localmente fora dos contêineres.

### Rotas do API Gateway

As rotas são definidas em `config-repo/api-gateway.properties`.

| Rota | Serviço de destino | Finalidade |
|---|---|---|
| `/api/shipments/**` | `import-management-service` | Operações de remessa |
| `/api/webhooks/siscomex/**` | `siscomex-integration-service` | Recebimento de notificações Siscomex |
| `/api/customs-declarations/**` | `siscomex-integration-service` | Operações de declarações aduaneiras |
| `/api/admin/**` | `siscomex-integration-service` | Operações administrativas |
| `/api/siscomex/catp/**` | `siscomex-integration-service` | Integração com o Catálogo de Produtos (CATP) |

O prefixo `lb://` utiliza o Spring Cloud LoadBalancer para resolver o serviço por meio do Eureka.

### Exemplos de requisições

Criar uma remessa:

```http
POST http://localhost:8080/api/shipments
Content-Type: application/json
Authorization: Bearer <access-token>
```

Consultar uma remessa:

```http
GET http://localhost:8080/api/shipments/{trackingNumber}
Authorization: Bearer <access-token>
```

Associar uma declaração aduaneira:

```http
POST http://localhost:8080/api/shipments/{trackingNumber}/customs-declarations
Content-Type: application/json
Authorization: Bearer <access-token>
```

Consultar uma declaração cadastrada:

```http
GET http://localhost:8080/api/customs-declarations/{id}
Authorization: Bearer <access-token>
```

Os contratos de requisição e resposta devem ser consultados na documentação de cada serviço.

## Integração com o Siscomex

O `siscomex-integration-service` concentra a comunicação com o Portal Único Siscomex e mantém a representação local das declarações aduaneiras.

A integração contempla operações relacionadas à DUIMP, incluindo consulta de informações, modelos, diagnósticos, registro e retificação, conforme as capacidades implementadas nos adaptadores e clientes de integração.

### Declarações aduaneiras

O serviço mantém um registro local de declarações com identificador interno, tipo, número, situação e datas de criação e atualização.

As situações atualmente definidas no modelo de domínio são:

| Situação | Descrição |
|---|---|
| `REGISTERED` | Declaração registrada localmente |
| `PROCESSING` | Em processamento |
| `UNDER_REVIEW` | Em análise |
| `CLEARED` | Liberada |
| `REJECTED` | Rejeitada |
| `CANCELLED` | Cancelada |

O domínio controla as transições permitidas entre essas situações e impede alterações inválidas.

Essas situações representam o modelo interno da aplicação. Não devem ser interpretadas como uma reprodução completa ou definitiva de todas as situações e etapas oficiais do ciclo de vida da DUIMP no Siscomex.

### Notificações do Siscomex

O serviço disponibiliza um endpoint para receber notificações de alteração de situação da DUIMP:

```http
POST /api/webhooks/siscomex/duimp
```

A requisição utiliza os seguintes cabeçalhos:

| Cabeçalho | Finalidade |
|---|---|
| `event-type` | Identifica o tipo de evento recebido |
| `secret` | Valida o segredo configurado para o webhook |
| `Content-Type` | Tipo do corpo JSON |

O tipo de evento atualmente aceito é:

```text
dimp-situacao-import
```

O processamento implementado:

1. Verifica se o segredo do webhook está configurado.
2. Compara o segredo recebido com o valor configurado.
3. Valida o tipo de evento.
4. Verifica se o corpo contém um objeto JSON válido.
5. Calcula um hash SHA-256 para identificar notificações duplicadas.
6. Persiste a notificação recebida.
7. Processa a notificação e tenta atualizar a situação da declaração correspondente.
8. Registra falhas de processamento para investigação.

O processamento é realizado pela aplicação após a persistência da notificação, sem depender de um broker de mensagens externo.

Respostas previstas pelo endpoint:

| HTTP | Comportamento |
|---|---|
| `202 Accepted` | Notificação processada/aceita |
| `401 Unauthorized` | Segredo ausente ou inválido |
| `400 Bad Request` | Tipo de evento não suportado ou JSON inválido |
| `503 Service Unavailable` | Segredo do webhook não configurado |

Uma notificação repetida é reconhecida pela proteção contra duplicidade e não deve gerar um novo registro de notificação.

## Persistência

A plataforma utiliza uma instância PostgreSQL com responsabilidades de persistência separadas por serviço.

| Serviço | Schema | Responsabilidade |
|---|---|---|
| Import Management Service | `public` | Dados das operações de importação e remessas |
| Siscomex Integration Service | `customs` | Declarações, consultas e notificações aduaneiras |
| Keycloak | Banco dedicado | Identidade e autenticação |

Cada serviço gerencia suas próprias migrações por meio do Flyway.

A camada de aplicação define interfaces de repositório, enquanto os adaptadores de infraestrutura implementam a persistência com Spring Data JPA e PostgreSQL.

Os modelos de domínio são separados das entidades de persistência. A conversão entre essas representações é realizada por mapeadores explícitos.

As alterações de schema devem ser feitas por novas migrações versionadas do Flyway.

Consulte [docs/persistence.md](docs/persistence.md) para mais detalhes sobre os limites de persistência.

## Segurança

O Keycloak fornece autenticação e gerenciamento de identidade para a plataforma.

A configuração local importa o realm localizado em:

```text
keycloak/realm-import/
```

### Autenticação das APIs

1. O cliente autentica-se no Keycloak.
2. O Keycloak emite um access token.
3. O cliente envia o JWT ao API Gateway.
4. O Gateway valida o token utilizando o issuer e o conjunto de chaves JWK configurados.
5. A requisição é encaminhada ao serviço de destino.
6. Os serviços de negócio aplicam suas próprias regras de autorização.

### Comunicação entre serviços

O `import-management-service` utiliza OAuth2 Client Credentials para autenticar suas chamadas ao `siscomex-integration-service`.

Isso mantém a autenticação entre serviços separada da autenticação dos usuários externos.

Credenciais, tokens, certificados e segredos não devem ser versionados no repositório.

## Executando localmente

### Pré-requisitos

- Git
- Docker Engine
- Docker Compose
- Java 25, caso deseje executar os serviços diretamente no host

### Configuração das variáveis de ambiente

Copie o arquivo de exemplo da raiz:

```bash
cp .env.example .env
```

Configure as seguintes variáveis no arquivo `.env`:

```dotenv
KEYCLOAK_ADMIN_USERNAME=admin
KEYCLOAK_ADMIN_PASSWORD=replace-with-a-strong-local-password
KEYCLOAK_DATABASE_PASSWORD=replace-with-another-strong-password
IMPORT_MANAGEMENT_SERVICE_CLIENT_SECRET=replace-with-a-local-client-secret
```

O `compose.yml` exige essas variáveis para inicializar o Keycloak e configurar a autenticação entre os serviços.

O `siscomex-integration-service` também utiliza um arquivo de ambiente próprio:

```text
siscomex-integration-service/.env
```

Crie esse arquivo localmente e configure as credenciais necessárias:

```dotenv
SISCOMEX_CLIENT_ID=your-siscomex-client-id
SISCOMEX_CLIENT_SECRET=your-siscomex-client-secret
SISCOMEX_WEBHOOK_SECRET=your-webhook-secret
```

O endereço base do Siscomex é configurado pelo Compose para o ambiente de validação:

```text
https://val.portalunico.siscomex.gov.br
```

As credenciais devem corresponder ao ambiente e às permissões disponíveis para a integração.

Não versione os arquivos `.env` nem credenciais reais.

### Inicializar a plataforma

Execute na raiz do repositório:

```bash
docker compose up -d --build
```

Verifique os contêineres:

```bash
docker compose ps
```

Acompanhe os logs de um serviço:

```bash
docker compose logs -f import-management-service
```

```bash
docker compose logs -f siscomex-integration-service
```

Acompanhe todos os serviços:

```bash
docker compose logs -f
```

### Encerrar a plataforma

Para parar os contêineres:

```bash
docker compose down
```

Para remover também os volumes persistentes:

```bash
docker compose down --volumes
```

**Atenção:** remover os volumes também remove os dados locais do PostgreSQL e do Keycloak.

## Health Checks

Os serviços Spring Boot utilizam Spring Boot Actuator para disponibilizar informações de saúde.

Exemplos de endereços locais:

```text
http://localhost:8080/actuator/health
http://localhost:8761/actuator/health
http://localhost:8888/actuator/health
```

Os serviços de negócio também disponibilizam seus endpoints Actuator na rede interna do Compose.

O API Gateway expõe o endpoint de gerenciamento de rotas conforme sua configuração.

## Build

O projeto pode ser compilado pela raiz utilizando o Maven Wrapper:

```bash
./mvnw clean package
```

Para compilar um módulo individual:

```bash
./mvnw -pl api-gateway -am clean package
```

```bash
./mvnw -pl import-management-service -am clean package
```

```bash
./mvnw -pl siscomex-integration-service -am clean package
```

O mesmo padrão pode ser utilizado para `config-server` e `discovery-server`.

## Testes

Execute os testes de todos os módulos:

```bash
./mvnw test
```

Execute os testes de um módulo específico:

```bash
./mvnw -pl import-management-service -am test
```

```bash
./mvnw -pl siscomex-integration-service -am test
```

Os testes utilizam JUnit, Mockito, Spring Test e Testcontainers, incluindo testes de integração com PostgreSQL.

A cobertura atual contempla regras de domínio, operações de aplicação, persistência, segurança, integração HTTP e processamento de notificações.

## CI e segurança

A automação do repositório utiliza GitHub Actions.

### Integração contínua

O workflow `.github/workflows/ci.yml`:

- Detecta quais módulos foram alterados.
- Executa os testes Maven dos módulos afetados.
- Utiliza Java 25.
- Disponibiliza PostgreSQL para os testes que dependem do banco.
- Executa os módulos em uma matriz de testes.
- Disponibiliza execução manual pelo GitHub Actions.

### Análise de segurança

O workflow `.github/workflows/security.yml` executa:

- CodeQL para análise estática de código Java/Kotlin.
- Dependency Review em Pull Requests.
- Verificação de dependências com severidade alta ou superior como critério de falha.

### Atualização de dependências

O Dependabot está configurado para verificar semanalmente:

- Dependências Maven da raiz e dos módulos.
- GitHub Actions utilizadas pelos workflows.

## Documentação

A documentação de arquitetura e implementação está distribuída entre `docs/` e os diretórios dos serviços.

| Documento | Conteúdo |
|---|---|
| [Persistência](docs/persistence.md) | Limites dos repositórios, domínio, entidades e transações |
| [Roadmap de integrações](docs/roadmap/integrations.md) | Evolução das integrações e funcionalidades pendentes |
| [API Gateway](api-gateway/README.md) | Roteamento, descoberta e configuração do Gateway |
| [Import Management Service](import-management-service/README.md) | Operações de importação e gerenciamento de remessas |
| [Siscomex Integration Service](siscomex-integration-service/README.md) | Declarações aduaneiras e integração com o Siscomex |
| [Discovery Server](discovery-server/README.md) | Registro e descoberta de serviços |
| [Config Server](config-server/README.md) | Configuração centralizada |
| [Config Repository](config-repo/README.md) | Propriedades compartilhadas e configuração dos serviços |

## Princípios de desenvolvimento

O projeto evolui de forma incremental, priorizando:

- Limites explícitos entre responsabilidades de negócio.
- Domínio independente dos detalhes de infraestrutura.
- Interfaces de aplicação e adaptadores de infraestrutura.
- Regras de negócio protegidas pelo modelo de domínio.
- Persistência controlada por migrações versionadas.
- Comunicação HTTP explícita entre serviços.
- Autenticação OAuth2 e autorização baseada em tokens.
- Integrações externas isoladas por adaptadores.
- Validação de entradas e tratamento explícito de falhas.
- Testes automatizados de regras de negócio e infraestrutura.
- Serviços independentes e configuração centralizada.

A arquitetura deve refletir as necessidades reais do domínio. Novas abstrações e mecanismos de comunicação só devem ser introduzidos quando houver uma necessidade funcional e operacional clara.

## Status do projeto

O projeto está em desenvolvimento ativo.

### Implementado

- [x] Estrutura multi-módulo Maven.
- [x] API Gateway com roteamento.
- [x] Descoberta de serviços com Eureka.
- [x] Configuração centralizada com Spring Cloud Config.
- [x] Integração com Keycloak.
- [x] Validação de JWT.
- [x] Autenticação OAuth2 entre serviços.
- [x] Persistência PostgreSQL.
- [x] Migrações com Flyway.
- [x] Domínio e persistência de operações de importação.
- [x] Registro e consulta de remessas.
- [x] Associação entre remessas e declarações aduaneiras.
- [x] Registro local de declarações aduaneiras.
- [x] Integração com operações DUIMP.
- [x] Estrutura de integração com o Catálogo de Produtos (CATP).
- [x] Recebimento de notificações Siscomex.
- [x] Proteção contra notificações duplicadas.
- [x] Atualização da situação local da declaração a partir de notificações.
- [x] Testes automatizados dos módulos.
- [x] Pipeline de CI com GitHub Actions.
- [x] Análise estática com CodeQL.
- [x] Revisão automatizada de dependências.
- [x] Atualizações automatizadas com Dependabot.

### Próximas etapas

- [ ] Completar o gerenciamento do ciclo de vida das credenciais Siscomex.
- [ ] Completar e validar o ciclo de autenticação externa.
- [ ] Expandir as operações DUIMP de acordo com a especificação oficial.
- [ ] Validar os fluxos de integração no ambiente oficial de validação.
- [ ] Refinar o tratamento de falhas e recuperação de notificações.
- [ ] Expandir os testes de integração e contratos HTTP.
- [ ] Melhorar rastreabilidade, métricas e observabilidade.
- [ ] Evoluir os fluxos de negócio conforme o entendimento do ciclo de vida aduaneiro.

O roadmap detalhado está disponível em [docs/roadmap/integrations.md](docs/roadmap/integrations.md).

## Repositório

[GitHub: ffakira/logistics-platform](https://github.com/ffakira/logistics-platform)
