# API Gateway

O API Gateway é o ponto de entrada HTTP externo da Logistics Platform. Utiliza Spring Cloud Gateway WebFlux para encaminhar requisições aos serviços de negócio por meio da descoberta de serviços do Eureka e do Spring Cloud LoadBalancer.

Também utiliza Spring Security OAuth2 Resource Server para validar tokens de acesso JWT emitidos pelo Keycloak.

## Responsabilidades

- Disponibilizar um único ponto de entrada HTTP para os clientes.
- Encaminhar requisições aos serviços de negócio utilizando seus nomes lógicos.
- Resolver instâncias dos serviços por meio do Eureka.
- Distribuir requisições utilizando Spring Cloud LoadBalancer.
- Validar tokens JWT com base no issuer e no endpoint JWK configurados.
- Recuperar configurações de roteamento e infraestrutura do Spring Cloud Config Server.
- Expor endpoints de saúde, informações da aplicação e gerenciamento do Gateway.

## Arquitetura

```mermaid
flowchart TD
    Client["Cliente HTTP"]
    Keycloak["Keycloak"]
    Gateway["API Gateway :8080"]
    Eureka["Eureka :8761"]
    Import["Import Management Service :8081"]
    Siscomex["Siscomex Integration Service :8082"]

    Client -->|"Access token"| Gateway
    Client -.->|"Autenticação"| Keycloak
    Gateway -.->|"Validação JWT"| Keycloak

    Gateway -->|"Resolução de instâncias"| Eureka
    Eureka -->|"Instâncias disponíveis"| Gateway

    Gateway -->|"/api/shipments/**"| Import
    Gateway -->|"/api/webhooks/siscomex/**"| Siscomex
    Gateway -->|"/api/customs-declarations/**"| Siscomex
    Gateway -->|"/api/admin/**"| Siscomex
    Gateway -->|"/api/siscomex/catp/**"| Siscomex
```

O Gateway utiliza identificadores lógicos de serviços, em vez de endereços fixos dos contêineres de backend. O Eureka disponibiliza as instâncias registradas, enquanto o Spring Cloud LoadBalancer seleciona o destino.

## Stack tecnológica

| Tecnologia | Finalidade |
|---|---|
| Java 25 | Runtime |
| Spring Boot 4.2.0 | Framework da aplicação |
| Spring Cloud 2026.0.0 | Infraestrutura para aplicações distribuídas |
| Spring Cloud Gateway WebFlux | Gateway de API reativo |
| Spring Cloud LoadBalancer | Balanceamento de carga no cliente |
| Netflix Eureka Client | Descoberta de serviços |
| Spring Cloud Config Client | Configuração centralizada |
| Spring Security OAuth2 Resource Server | Validação de JWT |
| Spring Boot Actuator | Endpoints de saúde e operação |
| Maven | Build e gerenciamento de dependências |

## Estrutura do projeto

```text
api-gateway/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── mvnw
├── mvnw.cmd
└── pom.xml
```

As definições de rotas e as principais propriedades de segurança são mantidas no repositório central de configurações, em vez de serem implementadas diretamente nas classes da aplicação.

## Configuração de roteamento

As definições atuais de rotas estão em:

```text
config-repo/api-gateway.properties
```

### Rotas configuradas

| ID da rota | Caminho | Destino |
|---|---|---|
| `import-management-service` | `/api/shipments/**` | `lb://import-management-service` |
| `siscomex-integration-service-webhooks` | `/api/webhooks/siscomex/**` | `lb://siscomex-integration-service` |
| `siscomex-integration-service-declarations` | `/api/customs-declarations/**` | `lb://siscomex-integration-service` |
| `siscomex-integration-service-admin` | `/api/admin/**` | `lb://siscomex-integration-service` |
| Rota CATP | `/api/siscomex/catp/**` | `lb://siscomex-integration-service` |

O esquema `lb://` instrui o Spring Cloud Gateway a resolver o destino utilizando o Spring Cloud LoadBalancer.

O Gateway encaminha o caminho original da requisição. Atualmente, não há configuração de reescrita de caminhos para essas rotas.

Os predicados das rotas correspondem aos caminhos, independentemente do método HTTP. O serviço de destino é responsável por tratar os métodos suportados e executar as validações de negócio.

### Exemplos de requisições

Registrar uma remessa:

```http
POST /api/shipments
```

Consultar uma remessa:

```http
GET /api/shipments/{trackingNumber}
```

Associar uma declaração aduaneira:

```http
POST /api/shipments/{trackingNumber}/customs-declarations
```

Receber uma notificação Siscomex:

```http
POST /api/webhooks/siscomex/duimp
```

Consultar uma declaração aduaneira:

```http
GET /api/customs-declarations/{id}
```

Operações administrativas:

```text
/api/admin/**
```

Operações relacionadas ao Catálogo de Produtos:

```text
/api/siscomex/catp/**
```

Os métodos HTTP e os contratos suportados por cada rota são definidos pelos controllers dos respectivos serviços.

## Segurança

O Keycloak fornece gerenciamento de identidade e acesso para a plataforma.

A configuração central do Gateway inclui as propriedades JWT do OAuth2 Resource Server:

```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8180/realms/logistics
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://keycloak:8080/realms/logistics/protocol/openid-connect/certs
```

A propriedade `issuer-uri` identifica o emissor esperado do token. O endereço `jwk-set-uri` disponibiliza as chaves públicas utilizadas para validar a assinatura do JWT.

Os endereços local e Docker são diferentes intencionalmente:

- `localhost:8180` é o endereço do Keycloak acessível pelo host.
- `keycloak:8080` é o endereço do Keycloak dentro da rede do Docker Compose.

### Fluxo de autenticação

1. O cliente autentica-se no Keycloak.
2. O Keycloak emite um token de acesso.
3. O cliente envia o token no cabeçalho `Authorization`.
4. A configuração de segurança do Gateway valida o token.
5. A requisição é encaminhada ao serviço de destino.

Exemplo:

```http
GET /api/shipments/TRK-2026-000001
Authorization: Bearer <access-token>
```

Os serviços de negócio também possuem suas próprias configurações de segurança. A autenticação realizada pelo Gateway não substitui a autenticação entre serviços.

### Autenticação entre serviços

O Import Management Service utiliza OAuth2 Client Credentials ao se comunicar com o Siscomex Integration Service.

Isso mantém a autenticação das chamadas internas separada da autenticação dos clientes externos.

## Configuração

O Gateway utiliza Spring Cloud Config Client para recuperar configurações centralizadas.

### Configuração local

Arquivo `src/main/resources/application.properties`:

```properties
spring.application.name=api-gateway
server.port=8080

spring.config.import=optional:configserver:http://localhost:8888

eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

### Configuração centralizada

O arquivo `config-repo/api-gateway.properties` contém:

- Porta HTTP da aplicação.
- Endereço do registro de serviços Eureka.
- Definições das rotas do Gateway.
- Exposição dos endpoints Actuator.
- Configuração de acesso ao gerenciamento do Gateway.
- Propriedades JWT do OAuth2 Resource Server.

O endereço do Eureka permite sobrescrita por meio da variável de ambiente:

```text
EUREKA_URL
```

No Docker Compose, o Gateway utiliza:

```text
http://config-server:8888
http://discovery-server:8761/eureka/
```

## Executando localmente

O Gateway depende do Config Server e do Eureka para sua integração normal com a plataforma.

Inicie os serviços de infraestrutura na raiz do repositório:

```bash
docker compose up -d discovery-server config-server
```

O Keycloak também precisa estar disponível quando houver necessidade de testar a autenticação JWT.

Execute o Gateway:

```bash
cd api-gateway
./mvnw spring-boot:run
```

O serviço estará disponível em:

```text
http://localhost:8080
```

Alternativamente, compile a aplicação:

```bash
./mvnw -B clean package
```

Execute o JAR gerado:

```bash
java -jar target/api-gateway-0.0.1-SNAPSHOT.jar
```

O Config Server, o Eureka Server e, para validação de JWT, o Keycloak devem estar acessíveis nos endereços configurados.

## Executando com Docker Compose

Na raiz do repositório:

```bash
docker compose up -d api-gateway
```

O Docker Compose inicia o Gateway e as dependências de infraestrutura declaradas no arquivo de composição.

O Gateway publica a porta `8080` no host.

Verifique o contêiner:

```bash
docker compose ps api-gateway
```

Consulte os logs:

```bash
docker compose logs -f api-gateway
```

## Endpoints Actuator

A configuração central expõe os seguintes endpoints Actuator:

| Endpoint | Finalidade |
|---|---|
| `/actuator/health` | Saúde da aplicação |
| `/actuator/info` | Informações da aplicação |
| `/actuator/gateway` | Informações de roteamento e operação do Gateway |

O acesso ao gerenciamento do Gateway está configurado como somente leitura.

Verifique a saúde da aplicação:

```bash
curl http://localhost:8080/actuator/health
```

Consulte as rotas configuradas:

```bash
curl http://localhost:8080/actuator/gateway/routes
```

Esses endpoints são destinados ao desenvolvimento e à inspeção operacional. Uma implantação em produção deve estabelecer políticas explícitas de segurança e acesso à rede para os endpoints de gerenciamento.

## Descoberta de serviços e balanceamento de carga

O Gateway utiliza identificadores lógicos:

```text
lb://import-management-service
lb://siscomex-integration-service
```

O esquema `lb://` instrui o Spring Cloud Gateway a resolver o destino por meio do Spring Cloud LoadBalancer.

O Eureka disponibiliza as instâncias registradas. Isso separa a configuração de roteamento da localização física das instâncias de backend.

Consequentemente, o Gateway não precisa manter endereços fixos dos contêineres `import-management-service` ou `siscomex-integration-service`.

## Escopo atual

### Implementado

- [x] Aplicação Spring Cloud Gateway WebFlux.
- [x] Cliente de descoberta de serviços Eureka.
- [x] Integração com Spring Cloud LoadBalancer.
- [x] Integração com Spring Cloud Config.
- [x] Rota para o Import Management Service.
- [x] Rota para webhooks do Siscomex.
- [x] Rota para declarações aduaneiras.
- [x] Rota para operações administrativas.
- [x] Rota para operações CATP.
- [x] Configuração OAuth2 Resource Server para JWT.
- [x] Configuração de issuer e JWK do Keycloak.
- [x] Exposição dos endpoints Actuator de saúde e gerenciamento do Gateway.
- [x] Integração com Docker Compose.

### Melhorias pendentes

- [ ] Rate limiting e controle de frequência de requisições.
- [ ] Estratégia centralizada de versionamento da API.
- [ ] Gerenciamento explícito de políticas CORS.
- [ ] Correlação de requisições e rastreamento distribuído.
- [ ] Circuit breaker e políticas de retry no Gateway.
- [ ] Segurança dos endpoints de gerenciamento adequada para produção.
- [ ] Políticas adicionais de segurança e testes automatizados específicos do Gateway.

## Melhorias futuras

Possíveis evoluções incluem:

1. **Gerenciamento de tráfego:** implementar rate limiting e controle de frequência.
2. **Resiliência:** introduzir circuit breakers e políticas de retry cuidadosamente delimitadas.
3. **Observabilidade:** adicionar rastreamento distribuído e correlation IDs entre os serviços.
4. **Versionamento de API:** estabelecer uma estratégia consistente para consumidores externos.
5. **Segurança operacional:** restringir endpoints de gerenciamento e definir políticas de acesso à rede para produção.

Essas melhorias são planejadas e não representam funcionalidades já implementadas.

## Documentação relacionada

- [Logistics Platform](../README.md)
- [Discovery Server](../discovery-server/README.md)
- [Config Server](../config-server/README.md)
- [Import Management Service](../import-management-service/README.md)
- [Siscomex Integration Service](../siscomex-integration-service/README.md)
