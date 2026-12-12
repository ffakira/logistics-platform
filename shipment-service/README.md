# Shipment Service

The Shipment Service manages shipment registration, shipment information, delivery lifecycle rules, and tracking history within the Logistics Platform.

It is a Spring Boot microservice built around a domain model that controls valid shipment state transitions and preserves tracking events.

## Responsibilities

- Register shipments accepted by a carrier.
- Retrieve shipments by tracking number.
- Maintain shipment details, sender and recipient addresses, and package information.
- Enforce valid shipment lifecycle transitions in the domain model.
- Maintain an append-only tracking-event history.
- Persist shipment data and tracking information in PostgreSQL.
- Provide the shipment-side persistence schema for customs declaration associations.

## Architecture

The service separates HTTP delivery, application use cases, domain behaviour, and persistence infrastructure.

```text
shipment-service/
└── src/
    ├── main/
    │   ├── java/dev/abacaxi/shipmentservice/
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

### Architectural boundaries

| Layer | Responsibility |
|---|---|
| Presentation | HTTP controllers, request validation, response DTOs |
| Application | Shipment registration use case and repository port |
| Domain | Shipment aggregate, package details, addresses, status transitions, tracking events |
| Infrastructure | Spring Data JPA, persistence entities, mapping, PostgreSQL adapter |

The application layer depends on the `ShipmentRepository` port. The infrastructure layer implements that port through `ShipmentPersistenceAdapter`.

The domain model does not depend on Spring MVC or JPA.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Runtime and language |
| Spring Boot 4.2.0 | Application framework |
| Spring Cloud 2026.0.0 | Service discovery and externalised configuration |
| Spring Data JPA | Persistence |
| PostgreSQL 18 | Relational database |
| Flyway | Database schema migrations |
| Jakarta Validation | HTTP request validation |
| Spring Actuator | Health and application information |
| Maven | Build and dependency management |
| Docker Compose | Local infrastructure |

## API

Base URL:

```text
http://localhost:8081
```

All endpoints are currently exposed under `/api/shipments`.

### Register a shipment

```http
POST /api/shipments
Content-Type: application/json
```

Example request:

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

A successful registration returns `201 Created`.

The `carrierId` must reference an existing carrier in the database.

The application validates the request, constructs the domain objects, creates the initial shipment state, and persists the aggregate.

A newly accepted shipment starts with:

```text
status: ACCEPTED
```

The domain also creates an initial tracking event describing carrier acceptance.

### Retrieve a shipment

```http
GET /api/shipments/{trackingNumber}
```

Example:

```http
GET /api/shipments/TRK-2026-000001
```

Returns the shipment response containing:

- Shipment ID
- Tracking number
- Carrier ID and carrier reference
- Current shipment status
- Origin and destination country codes
- Acceptance timestamp
- Estimated delivery timestamp
- Actual delivery timestamp, when available

Returns `404 Not Found` when the tracking number does not exist.

### Response example

```json
{
  "id": "22222222-2222-2222-2222-222222222222",
  "trackingNumber": "TRK-2026-000001",
  "carrierId": "11111111-1111-1111-1111-111111111111",
  "carrierReference": "CARRIER-REF-001",
  "status": "ACCEPTED",
  "originCountryCode": "BR",
  "destinationCountryCode": "DE",
  "acceptedAt": "2026-12-11T10:00:00Z",
  "estimatedDeliveryAt": "2026-12-20T12:00:00Z",
  "deliveredAt": null
}
```

The identifiers and timestamps above are illustrative.

## Shipment Domain

### Shipment lifecycle

The domain model enforces permitted transitions through `Shipment.transitionTo()`.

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

The complete transition rules are defined in the domain model:

| Current status | Allowed next status |
|---|---|
| ACCEPTED | IN_TRANSIT |
| IN_TRANSIT | CUSTOMS_CLEARANCE, OUT_FOR_DELIVERY, EXCEPTION |
| CUSTOMS_CLEARANCE | IN_TRANSIT, EXCEPTION |
| OUT_FOR_DELIVERY | DELIVERED, DELIVERY_FAILED |
| DELIVERY_FAILED | OUT_FOR_DELIVERY, RETURN_TO_SENDER |
| EXCEPTION | IN_TRANSIT, RETURN_TO_SENDER |
| DELIVERED | None |
| RETURN_TO_SENDER | None |

Invalid transitions raise `InvalidShipmentTransitionException`.

These lifecycle operations are implemented in the domain model. A dedicated HTTP endpoint for changing shipment status is not currently exposed.

### Tracking events

A shipment maintains a collection of tracking events.

Each event records:

- Event identifier
- Event type
- Description
- Optional location
- Optional country code
- Event source
- Optional external event identifier
- Time the event occurred
- Time the event was recorded

Supported event sources in the current domain and database schema include:

- `CARRIER`
- `INTERNAL`
- `SYSTEM`
- `CUSTOMS`

The domain returns an immutable copy of its tracking-event collection, preventing callers from directly modifying its history.

A dedicated HTTP endpoint for retrieving or managing tracking events is not currently exposed.

## Database

The service uses PostgreSQL and owns its shipment persistence schema.

Flyway manages schema changes under:

```text
src/main/resources/db/migration/
```

### Current migrations

| Migration | Description |
|---|---|
| V1 | Creates carriers, shipments, shipment addresses, and tracking events |
| V2 | Adds shipment-to-customs-declaration associations and the CUSTOMS tracking-event source |
| V3 | Changes country-code columns to VARCHAR |

### Main tables

| Table | Purpose |
|---|---|
| `carriers` | Carrier records referenced by shipments |
| `shipments` | Shipment details and current lifecycle state |
| `shipment_addresses` | Sender and recipient addresses |
| `tracking_events` | Shipment tracking history |
| `shipment_customs_declarations` | Association between shipments and customs declarations |

### Persistence considerations

- Shipment identifiers use UUIDs.
- Tracking numbers are unique.
- Carrier references are unique per carrier when provided.
- Shipment status values are constrained at database level.
- Package dimensions and weight must be positive.
- Sender and recipient roles are unique per shipment.
- Tracking events are indexed by shipment and occurrence timestamp.
- The shipment table includes a `version` column for optimistic-locking support in the persistence model.

Hibernate schema generation is configured with `ddl-auto=validate`. Flyway is responsible for applying schema changes.

## Customs Declaration Association

Migration V2 introduces `shipment_customs_declarations`.

The association stores:

- Its own identifier
- The shipment identifier
- The customs declaration identifier
- Declaration type
- Declaration number
- Creation timestamp

The declaration identifier references a record owned by `custom-services`.

There is deliberately no cross-service foreign key. Each microservice owns its own data and database constraints.

The association schema is present in the committed repository. The complete application-level association workflow and its HTTP endpoints are not yet represented in this GitHub version.

## Configuration

The service uses Spring Cloud Config for externalised configuration.

The committed configuration is located at:

```text
config-repo/shipment-service.properties
```

Important properties:

| Property | Default / configuration |
|---|---|
| `server.port` | `8081` |
| Eureka service URL | `http://localhost:8761/eureka/` |
| Database URL | `jdbc:postgresql://localhost:5432/logistics` |
| Database username | `logistics` |
| Database password | `logistics` |
| Hibernate DDL mode | `validate` |
| Flyway | Enabled |
| Open Session in View | Disabled |

The database settings support environment-variable overrides:

```text
DATABASE_URL
DATABASE_USERNAME
DATABASE_PASSWORD
```

The Eureka URL can be overridden with:

```text
EUREKA_URL
```

## Running Locally

### Prerequisites

- Java 25
- Docker and Docker Compose
- Git

### Start dependencies and the service

Run from the repository root:

```bash
docker compose up -d postgres discovery-server config-server shipment-service
```

Check the running containers:

```bash
docker compose ps
```

Inspect service logs:

```bash
docker compose logs -f shipment-service
```

The service is exposed on:

```text
http://localhost:8081
```

### Run with Maven

Start the infrastructure first:

```bash
docker compose up -d postgres discovery-server config-server
```

Then run the service:

```bash
cd shipment-service
./mvnw spring-boot:run
```

### Build

```bash
cd shipment-service
./mvnw clean package
```

Build without executing tests:

```bash
./mvnw clean package -DskipTests
```

## Health Check

Spring Boot Actuator exposes health and application information.

```http
GET /actuator/health
```

Local URL:

```text
http://localhost:8081/actuator/health
```

The current configuration exposes the `health` and `info` actuator endpoints over HTTP.

## Testing

Run the service tests:

```bash
cd shipment-service
./mvnw test
```

The committed tests include domain-level coverage for:

- Shipment creation after carrier acceptance
- Initial tracking-event creation
- Valid shipment status transitions
- Rejection of invalid transitions
- Protection against direct tracking-history modification

The Spring Boot application also includes a context-load test.

## Current Implementation Scope

The committed implementation provides:

- Shipment registration
- Shipment retrieval by tracking number
- Shipment aggregate and lifecycle rules
- Tracking-event domain model
- PostgreSQL persistence
- Flyway schema migrations
- Eureka client integration
- Spring Cloud Config integration
- Shipment-side customs association schema

The following capabilities are not yet exposed as completed HTTP workflows in this version:

- Shipment status update endpoint
- Tracking-event query endpoint
- Carrier management API
- Complete customs declaration association API
- Carrier tracking-provider integrations
- Shipment event publishing and consumption

## Related Services

| Service | Responsibility |
|---|---|
| API Gateway | External API entry point |
| Discovery Server | Service registration and discovery |
| Config Server | Centralised service configuration |
| Custom Services | Customs declarations and Siscomex integration |
| Shipment Service | Shipment lifecycle and tracking domain |

## Repository

[Logistics Platform](https://github.com/ffakira/logistics-platform)
