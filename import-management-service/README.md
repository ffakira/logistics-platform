# Import Management Service

O Import Management Service é responsável pelo gerenciamento de remessas (*shipments*), incluindo cadastro, consulta, regras de ciclo de vida, histórico de rastreamento e associação com declarações aduaneiras.

É um microsserviço Spring Boot organizado em torno de um modelo de domínio que controla as transições válidas de estado das remessas e mantém o histórico de rastreamento.

## Responsabilidades

- Registrar remessas aceitas por transportadoras.
- Consultar remessas pelo código de rastreamento.
- Manter informações da remessa, endereços do remetente e destinatário e dados dos pacotes.
- Aplicar as regras de transição do ciclo de vida de uma remessa.
- Manter um histórico de eventos de rastreamento.
- Associar declarações aduaneiras às remessas.
- Consultar declarações aduaneiras por meio do Siscomex Integration Service.
- Persistir remessas e informações de rastreamento no PostgreSQL.

## Arquitetura

O serviço separa a camada HTTP, os casos de uso da aplicação, o comportamento do domínio e a infraestrutura de persistência.

```text
import-management-service/
└── src/
    ├── main/
    │   ├── java/dev/abacaxi/importmanagement/
    │   │   ├── application/
    │   │   │   ├── port/
    │   │   │   └── service/
    │   │   ├── domain/
    │   │   │   ├── exception/
    │   │   │   └── model/
    │   │   ├── infrastructure/
    │   │   │   └── persistence/
    │   │   │       ├── adapter/
    │   │   │       ├── entity/
    │   │   │       └── mapper/
    │   │   └── presentation/
    │   │       └── http/
    │   │           └── dto/
    │   └── resources/
    │       ├── application.properties
    │       └── db/migration/
    └── test/
```

### Limites arquiteturais

| Camada | Responsabilidade |
|---|---|
| Presentation | Controllers HTTP, validação de requisições e DTOs de resposta |
| Application | Casos de uso, associação de declarações e portas de integração e persistência |
| Domain | Aggregate de remessa, dados dos pacotes, endereços, transições de estado e eventos de rastreamento |
| Infrastructure | Adaptadores de persistência, entidades JPA e mapeamento do banco de dados |

A camada de aplicação depende de portas para persistência e integração. Os adaptadores de infraestrutura implementam essas portas.

O modelo de domínio não depende de Spring MVC, Spring Data JPA ou detalhes de infraestrutura.

### Integrações externas

| Integração | Responsabilidade |
|---|---|
| Siscomex Integration Service | Consulta de declarações aduaneiras |
| PostgreSQL | Persistência de remessas e histórico de rastreamento |
| Eureka | Registro e descoberta de serviços |
| Spring Cloud Config | Configuração centralizada |
| API Gateway | Ponto de entrada HTTP externo |
| Keycloak | Emissão e validação de tokens de autenticação |

A comunicação com o Siscomex Integration Service ocorre por HTTP. O serviço de importação mantém os dados de sua própria remessa e armazena os metadados necessários para associá-la a uma declaração aduaneira.

## Stack tecnológica

| Tecnologia | Finalidade |
|---|---|
| Java 25 | Runtime e linguagem |
| Spring Boot 4.2.0 | Framework da aplicação |
| Spring Cloud 2026.0.0 | Descoberta de serviços e configuração externa |
| Spring Web MVC | API REST |
| Spring Security | Autenticação e autorização da API |
| Spring OAuth2 Client | Autenticação entre serviços |
| Spring OAuth2 Resource Server | Validação de tokens JWT |
| Spring Data JPA | Persistência |
| PostgreSQL 18 | Banco de dados relacional |
| Flyway | Migrações do schema |
| Jakarta Validation | Validação de requisições HTTP |
| Spring Actuator | Saúde e informações da aplicação |
| Maven | Build e gerenciamento de dependências |
| Docker Compose | Infraestrutura local |

## API

URL base local:

```text
http://localhost:8081
```

Os endpoints de remessas são disponibilizados sob:

```text
/api/shipments
```

### Registrar uma remessa

```http
POST /api/shipments
Content-Type: application/json
```

Exemplo de requisição:

```json
{
  "trackingNumber": "TRK-2026-000001",
  "carrierId": "11111111-1111-1111-1111-111111111111",
  "carrierReference": "CARRIER-REF-001",
  "packageDetails": {
    "description": "Electronic equipment",
    "weightKg": 2.500,
    "lengthCm": 30.00,
    "widthCm": 20.00,
    "heightCm": 15.00
  },
  "sender": {
    "fullName": "Example Sender",
    "phoneNumber": "+5511999999999",
    "addressLine1": "123 Example Street",
    "addressLine2": null,
    "city": "São Paulo",
    "region": "SP",
    "postalCode": "01000-000",
    "countryCode": "BR"
  },
  "recipient": {
    "fullName": "Example Recipient",
    "phoneNumber": "+493012345678",
    "addressLine1": "456 Example Avenue",
    "addressLine2": null,
    "city": "Berlin",
    "region": null,
    "postalCode": "10115",
    "countryCode": "DE"
  },
  "originCountryCode": "BR",
  "destinationCountryCode": "DE",
  "estimatedDeliveryAt": "2026-12-20T12:00:00Z"
}
```

Uma criação bem-sucedida retorna `201 Created`.

O campo `carrierId` deve referenciar uma transportadora existente no banco de dados.

O fluxo de registro:

1. Valida a requisição.
2. Constrói os objetos do domínio.
3. Cria a remessa no estado inicial.
4. Registra o evento inicial de rastreamento.
5. Persiste o aggregate.

Uma remessa recém-registrada inicia com o estado:

```text
status: ACCEPTED
```

O domínio também cria um evento inicial de rastreamento descrevendo a aceitação pela transportadora.

### Consultar uma remessa

```http
GET /api/shipments/{trackingNumber}
```

Exemplo:

```http
GET /api/shipments/TRK-2026-000001
```

A resposta contém:

- ID da remessa.
- Código de rastreamento.
- ID da transportadora e referência externa.
- Estado atual da remessa.
- Códigos dos países de origem e destino.
- Data e hora de aceitação.
- Previsão de entrega.
- Data e hora efetiva de entrega, quando disponível.
- Dados do pacote.
- Endereços do remetente e destinatário.
- Histórico de rastreamento.
- Declarações aduaneiras associadas.

Retorna `404 Not Found` quando o código de rastreamento não existe.

### Associar uma declaração aduaneira

```http
POST /api/shipments/{trackingNumber}/customs-declarations
Content-Type: application/json
```

Associa uma declaração aduaneira existente a uma remessa.

Exemplo:

```http
POST /api/shipments/TRK-2026-000001/customs-declarations
Content-Type: application/json
```

Corpo da requisição:

```json
{
  "declarationId": "33333333-3333-3333-3333-333333333333"
}
```

O `declarationId` deve corresponder a uma declaração registrada no Siscomex Integration Service.

Fluxo de associação:

1. O serviço localiza a remessa pelo código de rastreamento.
2. Consulta a declaração aduaneira por meio da integração com o Siscomex Integration Service.
3. Persiste a associação no banco de dados de sua própria responsabilidade.
4. Retorna a associação criada.

Uma associação bem-sucedida retorna `201 Created`.

Exemplo de resposta:

```json
{
  "id": "44444444-4444-4444-4444-444444444444",
  "shipmentId": "22222222-2222-2222-2222-222222222222",
  "declarationId": "33333333-3333-3333-3333-333333333333",
  "declarationType": "DUIMP",
  "declarationNumber": "26BR00000000001",
  "createdAt": "2026-12-11T10:00:00Z"
}
```

Os identificadores e timestamps do exemplo são ilustrativos.

### Consultar declarações associadas

As associações são incluídas na resposta de consulta da remessa.

```http
GET /api/shipments/{trackingNumber}
```

A propriedade `customsDeclarations` contém as declarações associadas à remessa.

Exemplo de fragmento da resposta:

```json
{
  "trackingNumber": "TRK-2026-000001",
  "customsDeclarations": [
    {
      "id": "44444444-4444-4444-4444-444444444444",
      "shipmentId": "22222222-2222-2222-2222-222222222222",
      "declarationId": "33333333-3333-3333-3333-333333333333",
      "declarationType": "DUIMP",
      "declarationNumber": "26BR00000000001",
      "createdAt": "2026-12-11T10:00:00Z"
    }
  ]
}
```

Atualmente, o controller não disponibiliza um endpoint separado para consultar associações aduaneiras.

## Domínio de remessas

### Ciclo de vida

O modelo de domínio controla as transições permitidas por meio de `Shipment.transitionTo()`.

```text
ACCEPTED
   |
   v
IN_TRANSIT
   |
   +----------------------+
   |                      |
   v                      v
CUSTOMS_CLEARANCE    OUT_FOR_DELIVERY
   |                      |
   v                      +----------> DELIVERED
IN_TRANSIT               |
   |                      +----------> DELIVERY_FAILED
   v                                      |
EXCEPTION                                +--> OUT_FOR_DELIVERY
   |                                     |
   +--> IN_TRANSIT                       +--> RETURN_TO_SENDER
   |
   +--> RETURN_TO_SENDER
```

As regras de transição são definidas no modelo de domínio:

| Estado atual | Próximos estados permitidos |
|---|---|
| ACCEPTED | IN_TRANSIT |
| IN_TRANSIT | CUSTOMS_CLEARANCE, OUT_FOR_DELIVERY, EXCEPTION |
| CUSTOMS_CLEARANCE | IN_TRANSIT, EXCEPTION |
| OUT_FOR_DELIVERY | DELIVERED, DELIVERY_FAILED |
| DELIVERY_FAILED | OUT_FOR_DELIVERY, RETURN_TO_SENDER |
| EXCEPTION | IN_TRANSIT, RETURN_TO_SENDER |
| DELIVERED | Nenhum |
| RETURN_TO_SENDER | Nenhum |

Transições inválidas lançam `InvalidShipmentTransitionException`.

Essas operações estão implementadas no modelo de domínio. Atualmente, não existe um endpoint HTTP dedicado para atualizar o estado da remessa.

### Eventos de rastreamento

Uma remessa mantém uma coleção de eventos de rastreamento.

Cada evento registra:

- Identificador do evento.
- Tipo do evento.
- Descrição.
- Localização opcional.
- Código do país opcional.
- Origem do evento.
- Identificador externo opcional.
- Data e hora em que o evento ocorreu.
- Data e hora em que o evento foi registrado.

As origens de evento suportadas incluem:

- `CARRIER`
- `INTERNAL`
- `SYSTEM`
- `CUSTOMS`

O domínio retorna uma cópia imutável da coleção de eventos, impedindo que consumidores modifiquem diretamente o histórico.

Os eventos de rastreamento são incluídos na resposta de consulta da remessa.

Atualmente, o controller não disponibiliza um endpoint separado para gerenciamento ou consulta de eventos de rastreamento.

## Integração com declarações aduaneiras

O Import Management Service não é responsável pelos registros das declarações aduaneiras. Essa responsabilidade pertence ao Siscomex Integration Service.

O serviço de importação armazena somente os metadados necessários para associar uma remessa a uma declaração.

### Modelo de associação

A tabela `shipment_customs_declarations` armazena:

- Identificador da associação.
- Identificador da remessa.
- Identificador da declaração aduaneira.
- Tipo da declaração.
- Número da declaração.
- Timestamp de criação.

Não existe uma chave estrangeira entre os bancos de dados dos serviços.

Cada microsserviço mantém a propriedade de seus próprios dados e das respectivas restrições de integridade.

### Comunicação entre serviços

A consulta de declarações ocorre por HTTP, por meio do Siscomex Integration Service.

O fluxo de associação não depende de broker ou de processamento assíncrono. A aplicação consulta a declaração durante a execução do caso de uso e persiste a associação após obter os dados necessários.

## Banco de dados

O serviço utiliza PostgreSQL e mantém a propriedade de seu schema de persistência.

O Flyway gerencia as alterações do banco de dados em:

```text
src/main/resources/db/migration/
```

### Migrações atuais

| Migração | Descrição |
|---|---|
| V1 | Cria transportadoras, remessas, endereços e eventos de rastreamento |
| V2 | Adiciona associações entre remessas e declarações aduaneiras e a origem `CUSTOMS` para eventos de rastreamento |
| V3 | Altera colunas de códigos de país para `VARCHAR` |

### Principais tabelas

| Tabela | Finalidade |
|---|---|
| `carriers` | Registros de transportadoras referenciados pelas remessas |
| `shipments` | Dados da remessa e estado atual do ciclo de vida |
| `shipment_addresses` | Endereços do remetente e destinatário |
| `tracking_events` | Histórico de rastreamento |
| `shipment_customs_declarations` | Associações entre remessas e declarações aduaneiras |

### Considerações sobre persistência

- Os identificadores de remessas utilizam UUID.
- Os códigos de rastreamento são únicos.
- As referências de transportadoras são únicas por transportadora quando informadas.
- Os valores de estado da remessa possuem restrições no banco de dados.
- Peso e dimensões dos pacotes devem ser positivos.
- Os papéis de remetente e destinatário são únicos por remessa.
- Os eventos de rastreamento são indexados por remessa e timestamp de ocorrência.
- A tabela de remessas possui uma coluna `version` para suporte a optimistic locking na camada de persistência.

O Hibernate utiliza `ddl-auto=validate`. As alterações de schema são aplicadas pelo Flyway.

## Configuração

O serviço utiliza Spring Cloud Config para obter configurações externas.

O arquivo centralizado está localizado em:

```text
config-repo/import-management-service.properties
```

Principais configurações:

| Propriedade | Valor padrão ou configuração |
|---|---|
| `server.port` | `8081` |
| URL do Eureka | `http://localhost:8761/eureka/` |
| URL do banco de dados | `jdbc:postgresql://localhost:5432/logistics` |
| Usuário do banco | `logistics` |
| Senha do banco | `logistics` |
| Modo DDL do Hibernate | `validate` |
| Flyway | Habilitado |
| Open Session in View | Desabilitado |
| URL do Siscomex Integration Service | `http://localhost:8082` |

As configurações de banco de dados aceitam sobrescrita por variáveis de ambiente:

```text
DATABASE_URL
DATABASE_USERNAME
DATABASE_PASSWORD
```

A URL do Eureka pode ser sobrescrita por:

```text
EUREKA_URL
```

A URL do Siscomex Integration Service pode ser configurada por:

```text
CUSTOM_SERVICES_BASE_URL
```

O segredo do cliente OAuth2 utilizado na comunicação entre serviços é fornecido por:

```text
IMPORT_MANAGEMENT_SERVICE_CLIENT_SECRET
```

As configurações de autenticação JWT utilizam:

```text
KEYCLOAK_ISSUER_URI
KEYCLOAK_JWK_SET_URI
```

Valores sensíveis devem ser fornecidos pelo ambiente de execução ou por um mecanismo apropriado de gerenciamento de segredos.

Nunca versione credenciais de produção, tokens de autenticação, chaves privadas ou senhas de banco de dados.

## Executando localmente

### Pré-requisitos

- Java 25.
- Docker e Docker Compose.
- Git.

### Iniciar dependências e serviço

Execute a partir da raiz do repositório:

```bash
docker compose up -d postgres discovery-server config-server import-management-service
```

Verifique os containers em execução:

```bash
docker compose ps
```

Consulte os logs:

```bash
docker compose logs -f import-management-service
```

O serviço estará disponível localmente em:

```text
http://localhost:8081
```

### Executar com Maven

Primeiro, inicie a infraestrutura:

```bash
docker compose up -d postgres discovery-server config-server
```

Em seguida, execute o serviço:

```bash
cd import-management-service
./mvnw spring-boot:run
```

### Build

```bash
cd import-management-service
./mvnw clean package
```

Para compilar sem executar os testes:

```bash
./mvnw clean package -DskipTests
```

## Health Check

O Spring Boot Actuator disponibiliza informações de saúde e da aplicação.

Endpoint:

```http
GET /actuator/health
```

URL local:

```text
http://localhost:8081/actuator/health
```

A configuração atual expõe os endpoints `health` e `info` do Actuator por HTTP.

## Testes

Execute os testes do serviço:

```bash
cd import-management-service
./mvnw test
```

A suíte de testes contempla:

### Domínio

- Criação de remessas após aceitação pela transportadora.
- Criação do evento inicial de rastreamento.
- Transições válidas de estado.
- Rejeição de transições inválidas.
- Proteção contra modificação direta do histórico de rastreamento.
- Registro de eventos de rastreamento aduaneiro.
- Detecção de eventos aduaneiros duplicados.

### Aplicação

- Associação de declarações aduaneiras.
- Consulta de declarações durante a associação.
- Processamento de associações repetidas.
- Evitar persistência desnecessária de remessas quando uma associação já existe, conforme as regras implementadas.

Os testes de idempotência devem ser interpretados dentro do escopo efetivamente coberto pela implementação. Eles não representam uma garantia geral contra todas as possíveis condições de concorrência no banco de dados.

## Escopo atual da implementação

Implementado:

- [x] Registro de remessas.
- [x] Consulta de remessas pelo código de rastreamento.
- [x] Aggregate de remessa e regras de ciclo de vida.
- [x] Modelo de domínio para eventos de rastreamento.
- [x] Persistência no PostgreSQL.
- [x] Migrações de schema com Flyway.
- [x] Integração com Eureka.
- [x] Integração com Spring Cloud Config.
- [x] Associação de declarações aduaneiras.
- [x] Consulta de declarações pelo Siscomex Integration Service.
- [x] Inclusão das associações na consulta de remessas.
- [x] Testes unitários do domínio e da aplicação.

Ainda não implementado como fluxo HTTP dedicado:

- [ ] Endpoint para atualização do estado da remessa.
- [ ] Endpoint dedicado para consulta de eventos de rastreamento.
- [ ] API de gerenciamento de transportadoras.
- [ ] Integrações com provedores externos de rastreamento de transportadoras.
- [ ] Publicação de eventos de remessa.
- [ ] API pública para gerenciamento de associações aduaneiras além da criação e consulta pela remessa.

## Serviços relacionados

| Serviço | Responsabilidade |
|---|---|
| API Gateway | Ponto de entrada da API externa |
| Discovery Server | Registro e descoberta de serviços |
| Config Server | Configuração centralizada |
| Siscomex Integration Service | Declarações aduaneiras e integração com Siscomex |
| Import Management Service | Ciclo de vida e rastreamento de remessas |

## Repositório

[Logistics Platform](https://github.com/ffakira/logistics-platform)
