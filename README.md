# Logistics Platform

A Java-based logistics platform exploring the modernisation of shipment operations through independently deployable services. The project focuses on shipment lifecycle management and the infrastructure required to support service discovery, centralised configuration, and API routing.

> **Project status:** Early development. The local Spring Cloud infrastructure is running; shipment API behaviour and external logistics integrations are still under development.

## Architecture

The current application layout consists of four Spring Boot applications and a PostgreSQL database:

| Component | Responsibility |
|---|---|
| `discovery-server` | Service registry using Netflix Eureka. |
| `config-server` | Centralised application configuration using Spring Cloud Config. |
| `api-gateway` | Entry point for HTTP traffic and service routing using Spring Cloud Gateway. |
| `shipment-service` | Shipment domain service, built with Spring MVC, Spring Data JPA, and Jakarta Validation. |
| `postgres` | Relational persistence for shipment data. |

### Request flow

```mermaid
flowchart LR
    Client --> Gateway[API Gateway]
    Gateway --> Eureka[Discovery Server]
    Eureka --> Shipment[Shipment Service]
    Shipment --> DB[(PostgreSQL)]
    Config[Config Server] -. configuration .-> Gateway
    Config -. configuration .-> Shipment
```

The gateway is configured to route `/api/shipments/**` to the `shipment-service` service ID through Eureka.

## Technology stack

- **Java:** 25
- **Spring Boot:** 4.2.0
- **Spring Cloud:** 2026.0.0
- **Build:** Maven
- **Service discovery:** Netflix Eureka
- **Centralised configuration:** Spring Cloud Config
- **API gateway:** Spring Cloud Gateway
- **Persistence:** PostgreSQL 18 and Spring Data JPA
- **Validation:** Jakarta Validation
- **Containerisation:** Docker and Docker Compose

## Repository layout

```text
logistics-platform/
├── api-gateway/
├── config-server/
├── discovery-server/
├── shipment-service/
├── Dockerfile
└── compose.yml
```

The root Dockerfile is shared by the Java applications, while Docker Compose coordinates the local services and database.

## Running locally

Requirements:

- Docker Engine
- Docker Compose
- Git

Build and start the environment from the repository root:

```bash
docker compose up --build
```

To stop the environment:

```bash
docker compose down
```

To stop it and remove the Compose-managed volumes as well:

```bash
docker compose down --volumes
```

Use the service configuration in `compose.yml` as the source of truth for local ports, environment variables, and database credentials.

## Current implementation status

- [x] Eureka discovery server
- [x] Spring Cloud Config Server
- [x] Spring Cloud API Gateway
- [x] Shipment service application scaffold
- [x] PostgreSQL container for local development
- [x] Docker Compose orchestration
- [x] Gateway route configured for the shipment service
- [ ] Shipment REST API and end-to-end request flow
- [ ] Database schema migrations
- [ ] Asynchronous messaging and event-driven workflows
- [ ] External carrier and customs-system integrations
- [ ] Production deployment and operational hardening

The services have been observed starting locally, with the API Gateway and Shipment Service registering with Eureka. A configured gateway route does not imply that the shipment HTTP endpoints are already implemented.

## Development direction

The platform is being developed incrementally. The intended domain capabilities include:

- Shipment creation and lifecycle tracking.
- Shipment status and tracking-event history.
- Integration with logistics operators and carriers.
- Asynchronous processing for workflows that benefit from messaging.
- Future integration with Brazilian foreign-trade systems where applicable.

Messaging infrastructure (such as Kafka or RabbitMQ), customs integrations, and production deployment are future work, not currently available features.

## Contributing

This is an actively evolving project. Keep service boundaries explicit, document architectural decisions, and update this README as implementation status changes.
