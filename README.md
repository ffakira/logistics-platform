# Logistics Platform

A Java-based, distributed logistics platform exploring shipment lifecycle management, customs operations, and integrations with external logistics and government systems.

The project is built as a collection of independently deployable Spring Boot services. It focuses on explicit service boundaries, domain-driven business rules, relational persistence, service discovery, centralised configuration, and asynchronous integration patterns.

## Architecture

The platform currently contains the following services and infrastructure:

| Component | Responsibility |
|---|---|
| `api-gateway` | HTTP entry point and service routing using Spring Cloud Gateway |
| `shipment-service` | Shipment registration, lifecycle domain, and tracking history |
| `custom-services` | Customs declaration management and Siscomex integration |
| `discovery-server` | Service registration and discovery using Netflix Eureka |
| `config-server` | Centralised application configuration using Spring Cloud Config |
| `postgres` | Relational persistence for application data |
| `kafka` | Message broker for asynchronous integration workflows |

### High-level architecture

```mermaid
flowchart TB
    Client[API Client]

    Gateway[API Gateway]
    Eureka[Discovery Server]
    Config[Config Server]

    Shipment[Shipment Service]
    Customs[Custom Services]

    DB[(PostgreSQL)]
    Kafka[(Kafka)]

    Client --> Gateway

    Gateway -->|Eureka discovery| Shipment

    Shipment --> DB
    Customs --> DB

    Customs <--> Kafka

    Gateway -. configuration .-> Config
    Shipment -. configuration .-> Config
    Customs -. configuration .-> Config

    Gateway -. service registry .-> Eureka
    Shipment -. service registration .-> Eureka
    Customs -. service registration .-> Eureka
```

The API Gateway currently routes `/api/shipments/**` to `shipment-service` using the logical service identifier `shipment-service`.

The services are independently deployable and own their respective application responsibilities. Sharing a PostgreSQL instance does not imply shared ownership of database tables.

### Service boundaries

**Shipment Service**

Owns shipment information, package details, sender and recipient addresses, shipment lifecycle rules, and tracking history.

**Custom Services**

Owns customs declarations and the integration boundary with Siscomex. It is responsible for customs-related persistence and external customs operations.

**Infrastructure Services**

Discovery Server and Config Server provide common infrastructure capabilities without owning logistics business data.

## Technology Stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Application framework | Spring Boot 4.2.0 |
| Distributed systems | Spring Cloud 2026.0.0 |
| API Gateway | Spring Cloud Gateway |
| Service discovery | Netflix Eureka |
| Configuration | Spring Cloud Config |
| HTTP APIs | Spring MVC |
| Persistence | Spring Data JPA and Hibernate |
| Database | PostgreSQL 18 |
| Schema migrations | Flyway |
| Messaging | Apache Kafka 4.1.1 |
| Validation | Jakarta Validation |
| Build | Maven |
| Containerisation | Docker |
| Local orchestration | Docker Compose |
| Application monitoring | Spring Boot Actuator |

## Repository Structure

```text
logistics-platform/
├── api-gateway/
├── config-repo/
├── config-server/
├── custom-services/
├── discovery-server/
├── docs/
├── shipment-service/
├── Dockerfile
├── compose.yml
└── README.md
```

Each application has its own Maven project and can be built independently.

The root Dockerfile is shared by the Java applications. Docker Compose coordinates the application containers and supporting infrastructure.

## API Access

The API Gateway is exposed on port `8080`.

| Service | Local address | Purpose |
|---|---|---|
| API Gateway | `http://localhost:8080` | External HTTP entry point |
| Shipment Service | `http://localhost:8081` | Shipment API |
| Custom Services | `http://localhost:8082` | Customs API |
| Discovery Server | `http://localhost:8761` | Eureka dashboard |
| Config Server | `http://localhost:8888` | Configuration server |
| PostgreSQL | `localhost:5432` | Database |
| Kafka | `localhost:9092` | Message broker |

### Current gateway route

```http
/api/shipments/**
```

The route uses service discovery and load balancing:

```text
lb://shipment-service
```

The gateway does not currently expose a configured customs-service route. Customs endpoints can be accessed through the custom service's own HTTP port.

## Running Locally

### Prerequisites

- Git
- Docker Engine
- Docker Compose
- Java 25 (for running applications outside Docker)

### Environment configuration

The `custom-services` container uses an environment file:

```text
custom-services/.env
```

Provide the required Siscomex credentials and webhook configuration before starting the complete Compose environment. Do not commit secrets or production credentials.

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
docker compose logs -f shipment-service
```

```bash
docker compose logs -f custom-services
```

Follow all service logs:

```bash
docker compose logs -f
```

### Stop the platform

```bash
docker compose down
```

To remove the Compose-managed volumes as well:

```bash
docker compose down --volumes
```

**Warning:** Removing volumes also removes persisted local PostgreSQL data.

## Database Architecture

The platform currently uses a shared PostgreSQL instance with service-owned schemas and persistence boundaries.

| Service | Database ownership |
|---|---|
| Shipment Service | `public` schema |
| Custom Services | `customs` schema |

Each service manages its own database migrations through Flyway.

The application layers define repository ports, while infrastructure adapters implement persistence using Spring Data JPA.

Domain objects and persistence entities are deliberately separated, with explicit mapping between the two representations.

For more information, see [Persistence Architecture](docs/persistence.md).

## Messaging and Integration

Apache Kafka is included in the local infrastructure.

The customs service is configured with an asynchronous event workflow, including an outbox polling configuration and a customs declaration status-change topic.

Configured topic:

```text
customs.declaration.status-changed
```

Kafka is intended to support decoupled communication and integration workflows without requiring synchronous service-to-service calls for every operation.

The platform also includes an integration boundary for Siscomex. External operations depend on the appropriate credentials, permissions, and availability of the government environment.

## Documentation

Architecture and implementation documentation is maintained under `docs/` and within individual service directories.

| Document | Description |
|---|---|
| [Persistence Architecture](docs/persistence.md) | Repository boundaries, domain/persistence separation, transactions, and optimistic locking |
| [Shipment Service](shipment-service/README.md) | Shipment domain and API |
| [Custom Services](custom-services/README.md) | Customs declarations and Siscomex integration |
| [Discovery Server](discovery-server/README.md) | Service registration and discovery |

## Development Principles

The project is developed incrementally, with emphasis on:

- Clear ownership of business capabilities and persistence.
- Explicit application ports and infrastructure adapters.
- Domain models responsible for business invariants.
- Database migrations instead of implicit schema generation.
- Service discovery rather than hard-coded service locations.
- Centralised configuration.
- Asynchronous messaging where it improves service decoupling.
- Reliable external integration through explicit boundaries.
- Observable and independently deployable services.

## Project Roadmap

The platform is still under active development. The following areas represent the broader engineering direction, not a claim that every capability is already implemented.

- [x] Spring Cloud service discovery
- [x] Centralised configuration
- [x] API Gateway and shipment routing
- [x] Shipment registration and retrieval
- [x] Shipment lifecycle domain model
- [x] PostgreSQL persistence and Flyway migrations
- [x] Customs declaration service foundation
- [x] Siscomex integration foundation
- [x] Kafka infrastructure and customs event configuration
- [ ] Complete shipment and customs application-level integration
- [ ] End-to-end event-driven shipment workflows
- [ ] Carrier integrations and tracking updates
- [ ] Integration reliability, retries, and failure handling
- [ ] Comprehensive integration and contract testing
- [ ] Production deployment and operational hardening

## Repository

[GitHub: ffakira/logistics-platform](https://github.com/ffakira/logistics-platform)
