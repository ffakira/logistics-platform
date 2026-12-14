

# Logistics Platform

A distributed logistics platform built with Java and Spring Boot. The platform explores shipment lifecycle management, customs operations, integration with Brazil's Siscomex Portal Único, and reliable asynchronous communication between independently deployable services.

The architecture uses explicit service boundaries, domain-driven business rules, relational persistence, service discovery, centralised configuration, OAuth2 authentication and event-driven integration.

## Architecture

### Services and infrastructure

| Component | Responsibility |
|---|---|
| `api-gateway` | External HTTP entry point, request routing and JWT validation |
| `import-management-service` | Shipment registration, lifecycle rules, tracking history and customs associations |
| `siscomex-integration-service` | Customs declarations, Siscomex integration, notification processing and customs events |
| `discovery-server` | Service registration and discovery using Netflix Eureka |
| `config-server` | Centralised application configuration using Spring Cloud Config |
| `keycloak` | Identity and access management, OAuth2 and JWT issuance |
| `postgres` | Application relational persistence |
| `keycloak-postgres` | Keycloak's dedicated relational persistence |
| `kafka` | Asynchronous inter-service messaging |

### High-level architecture

```mermaid
flowchart TB
    Client[API Client]

    subgraph Edge["API and Identity"]
        Gateway[API Gateway]
        Keycloak[Keycloak]
    end

    subgraph Services["Business Services"]
        Shipment[Shipment Service]
        Customs[Custom Services]
    end

    subgraph Infrastructure["Infrastructure"]
        Eureka[Discovery Server]
        Config[Config Server]
        Kafka[(Apache Kafka)]
        DB[(PostgreSQL)]
        KeyDB[(Keycloak PostgreSQL)]
    end

    Siscomex[Siscomex Portal Único]

    Client --> Gateway
    Client -. authentication .-> Keycloak
    Gateway -. JWT validation .-> Keycloak

    Gateway -->|Shipment APIs| Shipment
    Gateway -->|Customs APIs and webhooks| Customs

    Shipment -->|Declaration lookup| Customs
    Customs -->|External customs operations| Siscomex

    Shipment --> DB
    Customs --> DB
    Keycloak --> KeyDB

    Customs -->|Outbox publisher| Kafka
    Kafka -->|Customs status events| Shipment

    Gateway -. service discovery .-> Eureka
    Shipment -. service registration .-> Eureka
    Customs -. service registration .-> Eureka

    Gateway -. configuration .-> Config
    Shipment -. configuration .-> Config
    Customs -. configuration .-> Config
```

The services are independently deployable and own their respective application responsibilities.

Although the business services currently use a shared PostgreSQL instance, they maintain separate database schemas and persistence boundaries. No service should access another service's tables directly.

### Service boundaries

**Shipment Service**

Owns shipment information, package details, sender and recipient addresses, shipment lifecycle rules, customs declaration associations and tracking history.

**Custom Services**

Owns customs declaration data, Siscomex integration, webhook notification processing, customs event publishing and customs-related persistence.

**API Gateway**

Provides the external HTTP entry point. Routes are resolved through Eureka and Spring Cloud LoadBalancer. The gateway also validates JWTs issued by Keycloak.

**Infrastructure Services**

Eureka, Config Server and Keycloak provide common infrastructure capabilities without owning logistics business data.

## Technology Stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Application framework | Spring Boot 4.2.0 |
| Distributed systems | Spring Cloud 2026.0.0 |
| API Gateway | Spring Cloud Gateway WebFlux |
| Service discovery | Netflix Eureka |
| Configuration | Spring Cloud Config |
| Identity and access management | Keycloak 26.7.5 |
| Authentication | OAuth2, JWT and client credentials |
| HTTP APIs | Spring MVC and WebFlux |
| Persistence | Spring Data JPA and Hibernate |
| Database | PostgreSQL 18 |
| Schema migrations | Flyway |
| Messaging | Apache Kafka 4.1.1 |
| Kafka authentication | SASL/SCRAM-SHA-512 |
| Validation | Jakarta Validation |
| Build | Maven |
| Containerisation | Docker |
| Local orchestration | Docker Compose |
| Monitoring | Spring Boot Actuator |
| Testing | JUnit, Mockito, Spring Test, Testcontainers |

## Repository Structure

```text
logistics-platform/
├── api-gateway/
├── config-repo/
├── config-server/
├── siscomex-integration-service/
├── discovery-server/
├── import-management-service/
├── keycloak/
│   └── realm-import/
├── secrets/
├── docs/
│   ├── persistence.md
│   └── roadmap/
│       └── integrations.md
├── Dockerfile
├── compose.yml
└── README.md
```

Each application has its own Maven project and can be built independently.

The root Dockerfile is shared by the Java applications. Docker Compose coordinates application containers and supporting infrastructure.

## API Access

The API Gateway is the external HTTP entry point and listens on port `8080`.

| Component | Local address | Exposure |
|---|---|---|
| API Gateway | `http://localhost:8080` | Host |
| Keycloak | `http://localhost:8180` | Host, bound to loopback |
| Discovery Server | `http://localhost:8761` | Host |
| Config Server | `http://localhost:8888` | Host |
| PostgreSQL | `localhost:5432` | Host |
| Kafka | `localhost:29092` | Host, bound to loopback |
| Shipment Service | `import-management-service:8081` | Internal Compose network |
| Custom Services | `siscomex-integration-service:8082` | Internal Compose network |
| Keycloak PostgreSQL | `keycloak-postgres:5432` | Internal Compose network |
| Kafka internal listener | `kafka:9092` | Internal Compose network |

Shipment Service and Custom Services do not publish their HTTP ports to the host in the current Compose configuration. External API requests should go through the API Gateway.

### Configured gateway routes

Routes are maintained in `config-repo/api-gateway.properties`.

| Route | Destination | Purpose |
|---|---|---|
| `/api/shipments/**` | `lb://import-management-service` | Shipment operations |
| `/api/webhooks/siscomex/**` | `lb://siscomex-integration-service` | Siscomex webhook intake |
| `/api/customs-declarations/**` | `lb://siscomex-integration-service` | Customs declaration operations |
| `/api/admin/**` | `lb://siscomex-integration-service` | Administrative operations |

The `lb://` scheme delegates service resolution to Spring Cloud LoadBalancer using Eureka.

The backend services remain responsible for endpoint-level validation and business rules.

### Example requests

Register a shipment:

```http
POST http://localhost:8080/api/shipments
Content-Type: application/json
Authorization: Bearer <access-token>
```

Retrieve a shipment:

```http
GET http://localhost:8080/api/shipments/{trackingNumber}
Authorization: Bearer <access-token>
```

Associate a customs declaration:

```http
POST http://localhost:8080/api/shipments/{trackingNumber}/customs-declarations
Content-Type: application/json
Authorization: Bearer <access-token>
```

Retrieve a customs declaration:

```http
GET http://localhost:8080/api/customs-declarations/{id}
Authorization: Bearer <access-token>
```

Actual endpoint request contracts are documented in the individual service documentation.

## Security

Keycloak provides identity and access management for the platform.

The local environment imports a realm configuration from:

```text
keycloak/realm-import/
```

### Authentication flows

**External API authentication**

1. A client authenticates with Keycloak.
2. Keycloak issues an access token.
3. The client sends the JWT to the API Gateway.
4. The gateway validates the token using the configured issuer and JWK set.
5. The gateway forwards the request to the destination service.

**Service-to-service authentication**

Shipment Service uses OAuth2 client credentials when communicating with Custom Services.

This separates internal service authentication from external user authentication.

### Kafka authentication

Kafka uses SASL/SCRAM-SHA-512 authentication.

The application services use separate Kafka credentials:

- `import-management-service`
- `siscomex-integration-service`

The local Kafka broker also uses configured ACL authorisation.

Secrets and credentials are supplied through environment configuration and mounted secret files. They must not be committed to the repository.

## Database Architecture

The platform currently uses a shared PostgreSQL instance with service-owned schemas and persistence boundaries.

| Service | Schema | Ownership |
|---|---|---|
| Shipment Service | `public` | Shipment data and tracking |
| Custom Services | `customs` | Customs declarations, notifications and outbox data |
| Keycloak | Dedicated database | Identity and access management |

Each service manages its own application schema migrations through Flyway.

The application layers define repository ports, while infrastructure adapters implement persistence using Spring Data JPA.

Domain objects and persistence entities are deliberately separated, with explicit mapping between the two representations.

Database schema changes must be managed through versioned Flyway migrations.

For more information, see [Persistence Architecture](docs/persistence.md).

## Messaging and Integration

Apache Kafka supports asynchronous communication between the business services.

The platform uses the transactional outbox pattern to publish customs events reliably.

### Customs notification processing

Siscomex notifications are accepted by Custom Services and persisted before asynchronous processing.

The notification workflow includes:

- Duplicate notification protection using event hashes.
- Initial `RECEIVED` status.
- Asynchronous notification processing.
- `PROCESSED` status after successful processing.
- Failure tracking and dead-letter handling.
- Controlled replay of eligible failed notifications.

The notification processing topic is:

```text
customs.siscomex.duimp.notifications
```

### Customs declaration status events

When a customs declaration status changes, Custom Services persists the corresponding event in its transactional outbox.

The outbox publisher claims pending records and publishes them to Kafka.

Topic:

```text
customs.declaration.status-changed
```

Shipment Service consumes these events and records the customs status transition in the associated shipment's tracking history.

### Event processing workflow

```mermaid
sequenceDiagram
    participant Siscomex
    participant Customs as Custom Services
    participant DB as PostgreSQL
    participant Kafka
    participant Shipment as Shipment Service

    Siscomex->>Customs: Webhook notification
    Customs->>DB: Persist notification
    Customs->>DB: Persist notification outbox event
    Customs->>Kafka: Publish notification event
    Kafka->>Customs: Notification event
    Customs->>DB: Process and update declaration
    Customs->>DB: Persist customs status outbox event
    Customs->>Kafka: Publish status-change event
    Kafka->>Shipment: Consume status-change event
    Shipment->>DB: Record customs tracking event
```

### Delivery guarantees

The outbox implementation provides **at-least-once delivery**, not exactly-once delivery.

The publisher uses PostgreSQL row locking with `FOR UPDATE SKIP LOCKED`, claim ownership and leases to coordinate concurrent workers and recover abandoned claims.

A Kafka acknowledgement can succeed while the subsequent database update fails. In that case, an event may be published again after its claim expires.

Consumers must therefore be idempotent.

Shipment Service performs domain-level duplicate detection using the external customs event identifier before adding a tracking event.

The platform does not assume that Kafka delivery semantics alone guarantee exactly-once business effects.

## Running Locally

### Prerequisites

- Git
- Docker Engine
- Docker Compose
- Java 25, for running applications outside Docker

### Environment configuration

The Compose environment requires configuration from the root `.env` file and the Custom Services environment file.

The root `.env` must provide:

```text
KEYCLOAK_DATABASE_PASSWORD
KEYCLOAK_ADMIN_USERNAME
KEYCLOAK_ADMIN_PASSWORD
IMPORT_MANAGEMENT_SERVICE_CLIENT_SECRET
IMPORT_MANAGEMENT_SERVICE_KAFKA_PASSWORD
CUSTOM_SERVICES_KAFKA_PASSWORD
```

Custom Services also loads:

```text
siscomex-integration-service/.env
```

Provide the required Siscomex credentials and webhook configuration there.

Kafka requires the mounted configuration files under:

```text
secrets/
```

These include:

```text
kafka_server_jaas.conf
kafka-admin.properties
kafka-healthcheck.properties
```

Do not commit environment files containing real credentials or private secrets.

### Start the platform

Run from the repository root:

```bash
docker compose up -d --build
```

Inspect container status:

```bash
docker compose ps
```

Follow logs for a specific service:

```bash
docker compose logs -f import-management-service
```

```bash
docker compose logs -f siscomex-integration-service
```

Follow all service logs:

```bash
docker compose logs -f
```

### Stop the platform

```bash
docker compose down
```

To remove Compose-managed volumes as well:

```bash
docker compose down --volumes
```

**Warning:** Removing volumes also removes persisted local PostgreSQL, Keycloak and Kafka data.

## Health Checks

Spring Boot Actuator exposes health information for the application services.

Examples:

```text
http://localhost:8080/actuator/health
http://localhost:8761/actuator/health
http://localhost:8888/actuator/health
```

The business services also expose Actuator health endpoints on their internal Compose ports.

The API Gateway exposes its configured gateway management endpoint for route inspection.

## Building Services

Each Spring Boot application can be built independently.

For example:

```bash
./mvnw -f api-gateway/pom.xml clean package
```

```bash
./mvnw -f import-management-service/pom.xml clean package
```

```bash
./mvnw -f siscomex-integration-service/pom.xml clean package
```

The same approach applies to Config Server and Discovery Server.

## Testing

Run the test suite for each service independently.

For example:

```bash
./mvnw -f import-management-service/pom.xml test
```

```bash
./mvnw -f siscomex-integration-service/pom.xml test
```

The current test coverage includes:

- Shipment domain lifecycle rules.
- Customs declaration association.
- Customs status-change event processing.
- Shipment consumer idempotency.
- Customs notification processing.
- Dead-letter notification handling.
- Notification replay eligibility.
- Transactional outbox publishing.
- Outbox claim ownership and recovery.
- PostgreSQL-specific outbox SQL and concurrent claims using Testcontainers.

The reliability tests cover important failure and recovery behaviour, but they do not establish exactly-once delivery across distributed services.

## Documentation

Architecture and implementation documentation is maintained under `docs/` and within individual service directories.

| Document | Description |
|---|---|
| [Persistence Architecture](docs/persistence.md) | Repository boundaries, domain/persistence separation, transactions and optimistic locking |
| [Integration Roadmap](docs/roadmap/integrations.md) | Integration milestones, implementation status and remaining work |
| [API Gateway](api-gateway/README.md) | Routing, discovery and gateway configuration |
| [Shipment Service](import-management-service/README.md) | Shipment domain, API and customs event consumption |
| [Custom Services](siscomex-integration-service/README.md) | Customs declarations, Siscomex integration and event publishing |
| [Discovery Server](discovery-server/README.md) | Service registration and discovery |
| [Config Server](config-server/README.md) | Centralised application configuration |

## Development Principles

The project is developed incrementally, with emphasis on:

- Clear ownership of business capabilities and persistence.
- Explicit application ports and infrastructure adapters.
- Domain models responsible for business invariants.
- Database migrations instead of implicit schema generation.
- Service discovery rather than hard-coded service locations.
- Centralised configuration.
- OAuth2-based service authentication.
- Asynchronous messaging where it improves service decoupling.
- At-least-once delivery with idempotent consumers.
- Reliable external integration through explicit boundaries.
- Observable and independently deployable services.
- Automated verification of business and infrastructure behaviour.

## Project Status

The platform is under active development.

### Implemented

- [x] Spring Cloud service discovery.
- [x] Centralised configuration.
- [x] API Gateway and service routing.
- [x] Keycloak integration and JWT validation.
- [x] OAuth2 service-to-service authentication.
- [x] Kafka authentication using SASL/SCRAM-SHA-512.
- [x] Shipment registration and retrieval.
- [x] Shipment lifecycle domain model.
- [x] PostgreSQL persistence and Flyway migrations.
- [x] Customs declaration management foundation.
- [x] Siscomex webhook notification intake.
- [x] Customs notification processing and replay.
- [x] Transactional customs outbox.
- [x] Kafka customs status-change publishing.
- [x] Shipment customs declaration association.
- [x] Shipment customs status event consumption.
- [x] Domain-level duplicate customs tracking-event detection.
- [x] Outbox claim ownership and lease recovery.
- [x] PostgreSQL concurrency tests for outbox claims.
- [x] End-to-end customs-to-shipment event flow validation.

### Remaining work

- [ ] Complete Siscomex credential management.
- [ ] Complete and harden the external authentication lifecycle.
- [ ] Expand customs API operations against the official Siscomex API.
- [ ] Verify failure and recovery scenarios across the full event workflow.
- [ ] Define out-of-order event handling.
- [ ] Expand integration and contract testing.
- [ ] Improve distributed tracing and correlation IDs.
- [ ] Add operational metrics and alerting.
- [ ] Complete CI/CD workflows.
- [ ] Prepare production deployment and operational hardening.

The detailed implementation roadmap is maintained in [docs/roadmap/integrations.md](docs/roadmap/integrations.md).

## Repository

[GitHub: ffakira/logistics-platform](https://github.com/ffakira/logistics-platform)

