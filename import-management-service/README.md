

# Shipment Service

Shipment Service manages shipment registration, shipment information, delivery lifecycle rules, tracking history and customs declaration associations within the Logistics Platform.

It is a Spring Boot microservice built around a domain model that controls valid shipment state transitions and preserves tracking events. It also consumes customs declaration status-change events published by Custom Services through Apache Kafka.

## Responsibilities

- Register shipments accepted by a carrier.
- Retrieve shipments by tracking number.
- Maintain shipment details, sender and recipient addresses, and package information.
- Enforce valid shipment lifecycle transitions in the domain model.
- Maintain an append-only tracking-event history.
- Associate customs declarations with shipments.
- Retrieve associated customs declaration information.
- Consume customs declaration status-change events from Kafka.
- Record customs status changes in shipment tracking history.
- Prevent duplicate customs tracking events.
- Persist shipment data and tracking information in PostgreSQL.

## Architecture

The service separates HTTP delivery, application use cases, domain behaviour, and persistence infrastructure.

```text
import-management-service/
└── src/
    ├── main/
    │   ├── java/dev/abacaxi/importmanagement/
    │   │   ├── application/
    │   │   │   ├── event/
    │   │   │   ├── port/
    │   │   │   └── service/
    │   │   ├── domain/
    │   │   │   ├── exception/
    │   │   │   └── model/
    │   │   ├── infrastructure/
    │   │   │   ├── messaging/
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
| Application | Shipment use cases, customs association, event processing and repository ports |
| Domain | Shipment aggregate, package details, addresses, status transitions and tracking events |
| Infrastructure | Persistence adapters, JPA entities, database mapping and Kafka consumers |

The application layer depends on repository and integration ports. Infrastructure adapters implement those ports.

The domain model does not depend on Spring MVC, Kafka or JPA.

### External integrations

| Integration | Responsibility |
|---|---|
| Custom Services | Customs declaration lookup and association |
| Apache Kafka | Asynchronous customs status-change events |
| PostgreSQL | Shipment and tracking persistence |
| Eureka | Service discovery |
| Spring Cloud Config | Centralised configuration |
| API Gateway | External HTTP entry point |

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Runtime and language |
| Spring Boot 4.2.0 | Application framework |
| Spring Cloud 2026.0.0 | Service discovery and externalised configuration |
| Spring Web | REST API |
| Spring Security | API and service authentication |
| Spring OAuth2 Client | Service-to-service authentication |
| Spring Kafka | Event consumption |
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

All shipment endpoints are exposed under:

```text
/api/shipments
```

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

The application validates the request, constructs the domain objects, creates the initial shipment state and persists the aggregate.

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
- Package details
- Sender and recipient addresses
- Tracking-event history
- Associated customs declarations

Returns `404 Not Found` when the tracking number does not exist.

### Associate a customs declaration

```http
POST /api/shipments/{trackingNumber}/customs-declarations
Content-Type: application/json
```

Associates an existing customs declaration with a shipment.

Example:

```http
POST /api/shipments/TRK-2026-000001/customs-declarations
Content-Type: application/json
```

Request:

```json
{
  "declarationId": "33333333-3333-3333-3333-333333333333"
}
```

The `declarationId` must reference a declaration registered in Custom Services.

The association workflow is:

1. Shipment Service finds the shipment by tracking number.
2. It retrieves the customs declaration through the Custom Services integration.
3. It persists the association in its own database.
4. It returns the created association.

A successful association returns `201 Created`.

Example response:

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

The identifiers and timestamps are illustrative.

### Retrieve associated customs declarations

Customs associations are included in the shipment retrieval response.

```http
GET /api/shipments/{trackingNumber}
```

The `customsDeclarations` property contains the declarations associated with that shipment.

Example response fragment:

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

There is no separate customs-association retrieval endpoint in the current controller.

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

The transition rules are defined in the domain model:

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

Supported event sources include:

- `CARRIER`
- `INTERNAL`
- `SYSTEM`
- `CUSTOMS`

The domain returns an immutable copy of its tracking-event collection, preventing callers from directly modifying its history.

Tracking events are included in the shipment retrieval response.

There is no separate tracking-event management endpoint in the current controller.

## Customs Declaration Integration

Shipment Service does not own customs declaration records. Custom Services remains responsible for declaration data and its integration with Siscomex.

Shipment Service stores only the association metadata needed to connect a shipment to a customs declaration.

### Association model

The `shipment_customs_declarations` table stores:

- Association identifier
- Shipment identifier
- Customs declaration identifier
- Declaration type
- Declaration number
- Creation timestamp

There is deliberately no cross-service foreign key to the Custom Services database.

Each microservice owns its own data and database constraints.

### Customs status-change events

Custom Services publishes customs declaration status-change events through Kafka.

Shipment Service consumes events from:

```text
customs.declaration.status-changed
```

The consumer group is:

```text
import-management-service
```

The event contains:

| Field | Purpose |
|---|---|
| `eventId` | Unique event identifier |
| `declarationId` | Customs declaration identifier |
| `declarationNumber` | Declaration number |
| `declarationType` | Declaration type |
| `previousStatus` | Previous customs status |
| `currentStatus` | New customs status |
| `siscomexStatus` | Original Siscomex status |
| `siscomexVersion` | Siscomex declaration version |
| `occurredAt` | Original event occurrence timestamp |
| `receivedAt` | Timestamp when the event was received |

### Event processing workflow

```text
             Custom Services
                    |
                    v
                  Kafka
                    |
                    v
       customs.declaration.status-changed
                    |
                    v
         CustomsDeclarationEventListener
                    |
                    v
 ProcessCustomsDeclarationStatusChangedService
                    |
                    v
       Find declaration associations
                    |
                    v
           Find associated shipments
                    |
                    v
          Check external event ID
                    |
             +------+------+
             |             |
             v             v
          Duplicate     New event
             |             |
             v             v
           Ignore      Record tracking event
                           |
                           v
                     Persist shipment
```

For each association matching the declaration identifier, the application:

1. Retrieves the associated shipment.
2. Builds a tracking-event description from the customs status transition.
3. Uses the event identifier as the external event identifier.
4. Checks whether that customs event has already been recorded.
5. Persists the shipment only when a new event is added.

Customs events are recorded with the `CUSTOMS` source and `CUSTOMS_CLEARANCE` event type.

The customs event creates a tracking-history entry. It does not independently invoke the shipment lifecycle transition operation or change the shipment's current status.

### Duplicate event handling

The shipment domain method:

```java
recordCustomsDeclarationStatusChange(
    String description,
    String externalEventId,
    Instant occurredAt
)
```

checks existing tracking events for a matching external event identifier from the `CUSTOMS` source.

Its return value indicates whether a new tracking event was recorded:

| Return value | Meaning |
|---|---|
| `true` | New customs tracking event recorded |
| `false` | Matching event already exists |

This provides domain-level duplicate detection when the same event is processed again.

The implementation is designed for at-least-once message delivery. It should not be interpreted as an exactly-once processing guarantee.

### Event timestamp handling

The consumer uses the original event occurrence timestamp when it can parse it as an ISO-8601 instant or an ISO-8601 timestamp with an explicit offset.

If the timestamp is missing or cannot be parsed, it falls back to the event's `receivedAt` timestamp.

## Database

The service uses PostgreSQL and owns its shipment persistence schema.

Flyway manages schema changes under:

```text
src/main/resources/db/migration/
```

### Current migrations

| Migration | Description |
|---|---|
| V1 | Creates carriers, shipments, shipment addresses and tracking events |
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

## Configuration

The service uses Spring Cloud Config for externalised configuration.

The committed configuration is located at:

```text
config-repo/import-management-service.properties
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
| Customs Service URL | `http://localhost:8082` |
| Kafka bootstrap servers | `localhost:29092` |
| Kafka consumer group | `import-management-service` |
| Customs event topic | `customs.declaration.status-changed` |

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

Kafka authentication uses the configured SCRAM-SHA-512 mechanism and the following environment variables:

```text
KAFKA_USERNAME
KAFKA_PASSWORD
```

Service-to-service OAuth2 client credentials are configured for Custom Services:

```text
IMPORT_MANAGEMENT_SERVICE_CLIENT_SECRET
```

Sensitive configuration must be supplied through environment variables or an appropriate secrets-management mechanism.

Never commit production credentials, authentication tokens, private keys or database passwords.

## Running Locally

### Prerequisites

- Java 25
- Docker and Docker Compose
- Git

### Start dependencies and the service

Run from the repository root:

```bash
docker compose up -d postgres discovery-server config-server import-management-service
```

Check the running containers:

```bash
docker compose ps
```

Inspect service logs:

```bash
docker compose logs -f import-management-service
```

The service is exposed locally on:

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
cd import-management-service
./mvnw spring-boot:run
```

### Build

```bash
cd import-management-service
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
cd import-management-service
./mvnw test
```

The test suite includes coverage for:

### Domain

- Shipment creation after carrier acceptance.
- Initial tracking-event creation.
- Valid shipment status transitions.
- Rejection of invalid transitions.
- Protection against direct tracking-history modification.
- Customs tracking-event recording.
- Duplicate customs event detection.
- Handling of different external event identifiers.

### Application

- Customs declaration association.
- Customs declaration status-change processing.
- Repeated event processing.
- Avoiding unnecessary shipment persistence for duplicate events.

### Messaging

- Customs event payload deserialisation.
- Kafka listener processing.
- Event-to-shipment association lookup.

The current idempotency tests verify domain-level duplicate detection and repeated processing behaviour. They do not establish exactly-once delivery or database-level protection against every possible concurrent processing race.

## Current Implementation Scope

Implemented:

- [x] Shipment registration.
- [x] Shipment retrieval by tracking number.
- [x] Shipment aggregate and lifecycle rules.
- [x] Tracking-event domain model.
- [x] PostgreSQL persistence.
- [x] Flyway schema migrations.
- [x] Eureka client integration.
- [x] Spring Cloud Config integration.
- [x] Customs declaration association.
- [x] Customs declaration lookup through Custom Services.
- [x] Customs associations included in shipment retrieval.
- [x] Kafka customs status-change consumer.
- [x] Customs tracking-event creation.
- [x] Domain-level duplicate customs event detection.
- [x] Shipment Service unit tests.

Not yet implemented as dedicated HTTP workflows:

- [ ] Shipment status update endpoint.
- [ ] Dedicated tracking-event query endpoint.
- [ ] Carrier management API.
- [ ] Carrier tracking-provider integrations.
- [ ] Shipment event publishing.
- [ ] Public API for customs association management beyond creation and shipment retrieval.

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

