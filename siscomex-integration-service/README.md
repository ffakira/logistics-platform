

# Custom Services

Custom Services is the customs integration service within the Logistics Platform. It manages customs declarations and provides the integration boundary between internal logistics services and Brazil's Siscomex Portal Único.

The service owns customs declaration data, handles Siscomex communication, processes incoming customs notifications and publishes customs events to other services through Kafka.

## Responsibilities

- Register and retrieve customs declarations.
- Support DUIMP declaration operations.
- Consult declaration information through Siscomex.
- Retrieve DUIMP models, item models and registration models.
- Receive and validate Siscomex webhook notifications.
- Deduplicate incoming notifications.
- Process customs status notifications asynchronously.
- Track notification processing status and failures.
- Support controlled replay of eligible failed notifications.
- Publish customs declaration status-change events.
- Maintain reliable asynchronous communication through a transactional outbox.

## Architecture

Custom Services operates independently from other Spring Boot services in the logistics platform.

```text
                   Siscomex
                      |
                      | Webhook
                      v
               Custom Services
                      |
              +-------+--------+
              |                |
              v                v
          PostgreSQL       Siscomex API
          customs schema
              |
       +------+------+
       |             |
       v             v
   Notification    Transactional
      Inbox          Outbox
       |                |
       v                v
   Notification     Outbox Publisher
    Consumer            |
       |                v
       v              Kafka
   Declaration          |
    Status              v
                    Shipment Service
                         |
                         v
                   Tracking History
```

### Service boundaries

| Component | Responsibility |
|---|---|
| Custom Services | Customs declaration business operations |
| PostgreSQL | Customs-owned persistent data |
| Siscomex | External customs integration |
| Kafka | Asynchronous event distribution |
| Shipment Service | Shipment lifecycle and customs associations |
| API Gateway | External HTTP entry point |

Custom Services owns its customs declaration data. Other services must retrieve customs information through its API or consume published events. They must not access its database tables directly.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Application runtime |
| Spring Boot 4.2.0 | Application framework |
| Spring Web | REST API |
| Spring Security | API and resource-server security |
| Spring Data JPA | Persistence |
| Spring JDBC | PostgreSQL outbox claiming |
| PostgreSQL 18 | Relational database |
| Flyway | Database migrations |
| Spring Cloud Config | Centralised configuration |
| Eureka | Service discovery |
| Apache Kafka 4.1.1 | Event-driven communication |
| Maven | Dependency management and builds |
| Docker Compose | Local development environment |

## API

Base URL:

```text
http://localhost:8082
```

### Register a customs declaration

`POST /api/customs-declarations`

Registers a customs declaration in the platform.

Example:

```bash
curl -i -X POST \
  http://localhost:8082/api/customs-declarations \
  -H "Content-Type: application/json" \
  -d '{
    "type": "DUIMP",
    "declarationNumber": "26BR00000000001"
  }'
```

A successful registration returns `201 Created`.

### Retrieve a customs declaration

`GET /api/customs-declarations/{id}`

Retrieves a locally registered customs declaration by its internal UUID.

Example:

```bash
curl -i \
  http://localhost:8082/api/customs-declarations/00000000-0000-0000-0000-000000000000
```

Example response:

```json
{
  "id": "00000000-0000-0000-0000-000000000000",
  "type": "DUIMP",
  "declarationNumber": "26BR00000000001",
  "status": "REGISTERED",
  "createdAt": "2026-12-11T21:12:52.125528Z",
  "updatedAt": "2026-12-11T21:12:52.125528Z"
}
```

The identifiers and timestamps are illustrative.

### Consult a customs declaration

`GET /api/customs-declarations/{id}/consult?version={version}`

Consults a declaration through the external customs integration.

Example:

```bash
curl -i \
  "http://localhost:8082/api/customs-declarations/00000000-0000-0000-0000-000000000000/consult?version=1"
```

This operation is distinct from local declaration retrieval:

- Local retrieval reads information already stored by Custom Services.
- Consultation communicates with the external Siscomex integration.

The consultation result depends on valid credentials, declaration availability, permissions and the external environment.

### DUIMP model operations

The service also exposes endpoints for retrieving DUIMP models and related information.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/customs-declarations/siscomex/model` | Retrieve a DUIMP model |
| GET | `/api/customs-declarations/siscomex/model/items` | Retrieve a DUIMP items model |
| GET | `/api/customs-declarations/siscomex/model/registration` | Retrieve a DUIMP registration model |
| POST | `/api/customs-declarations/siscomex/{number}/{version}/diagnostics` | Request DUIMP diagnostics |
| GET | `/api/customs-declarations/siscomex/{number}/{version}/diagnostics` | Retrieve DUIMP diagnostics |

The model endpoints require `number` and `version` query parameters.

Example:

```bash
curl -i \
  "http://localhost:8082/api/customs-declarations/siscomex/model?number=26BR00000000001&version=1"
```

These operations depend on the corresponding Siscomex API capabilities and integration configuration.

## Siscomex Webhook Integration

Custom Services exposes a webhook endpoint for receiving DUIMP status notifications.

```http
POST /api/webhooks/siscomex/duimp
```

The endpoint expects the following headers:

| Header | Purpose |
|---|---|
| `event-type` | Identifies the notification type |
| `secret` | Validates the configured webhook secret |
| `Content-Type` | JSON request body |

Currently supported event type:

```text
dimp-situacao-import
```

The webhook secret is configured through:

```text
SISCOMEX_WEBHOOK_SECRET
```

The endpoint validates:

- Webhook secret configuration.
- Supplied secret using constant-time comparison.
- Supported event type.
- JSON payload validity.
- Payload root structure.

### Webhook responses

| HTTP status | Behaviour |
|---|---|
| `202 Accepted` | Notification accepted for asynchronous processing |
| `401 Unauthorized` | Invalid or missing webhook secret |
| `400 Bad Request` | Unsupported event type or invalid payload |
| `503 Service Unavailable` | Webhook secret is not configured |

The accepted response distinguishes between:

```text
QUEUED
DUPLICATE
```

A duplicate notification is acknowledged without creating another notification record.

### Notification processing lifecycle

Incoming notifications are persisted before asynchronous processing.

```text
Siscomex Webhook
       |
       v
Validate Request
       |
       v
Calculate Event Hash
       |
       v
Persist Notification
       |
       v
Notification Outbox
       |
       v
Kafka
       |
       v
Notification Consumer
       |
       v
Apply Declaration Status
       |
       v
Mark PROCESSED
```

Notifications use the following processing states:

| Status | Meaning |
|---|---|
| `RECEIVED` | Notification has been accepted and is awaiting successful processing |
| `PROCESSED` | Notification has been successfully applied |

Incoming notification hashes provide duplicate protection through a database uniqueness constraint.

The consumer checks the persisted notification status before processing. Successfully processed notifications are not applied again when the same queued notification is delivered again.

### Failure handling and dead-letter processing

Failed notification processing is handled through Kafka's dead-letter topic.

The dead-letter consumer:

- Reads the original notification reference.
- Extracts the Kafka failure reason when available.
- Records the failure against the notification.
- Preserves failure information for investigation.

The notification persistence model tracks:

- Dead-letter timestamp.
- Failure reason.
- Replay count.
- Last replay timestamp.

### Notification replay

`ReplaySiscomexNotificationService` provides controlled replay of eligible failed notifications.

The replay operation:

1. Validates that the notification is eligible for replay.
2. Clears the previous dead-letter information.
3. Increments the replay count.
4. Records the replay timestamp.
5. Persists a new outbox event for asynchronous processing.

Replay is implemented as an application service. A dedicated public HTTP replay endpoint is not currently documented as available.

## Event-Driven Communication

Custom Services publishes customs declaration status changes through Apache Kafka.

Configured event topic:

```text
customs.declaration.status-changed
```

The event publishing workflow uses the transactional outbox pattern.

### Transactional outbox

Business changes and their corresponding outbox records are persisted within the same database transaction.

```text
Application Service
       |
       v
Database Transaction
       |
       +------ Customs Declaration Update
       |
       +------ Outbox Event
                    |
                    v
              Outbox Publisher
                    |
                    v
                   Kafka
                    |
                    v
              Shipment Service
```

The outbox publisher periodically searches for pending events.

The current implementation includes:

- Scheduled outbox polling.
- Batch claiming of pending events.
- PostgreSQL `FOR UPDATE SKIP LOCKED`.
- Claim identifiers for ownership verification.
- Time-limited claim leases.
- Recovery of expired claims.
- Kafka publication acknowledgement.
- Conditional publication marking.
- Claim release after publication failure where possible.

### Concurrent outbox claiming

Multiple publisher workers must not claim the same event simultaneously.

PostgreSQL row locking and `SKIP LOCKED` allow workers to claim different available records without waiting for records already locked by another worker.

Claims are associated with a unique claim identifier and an expiration timestamp.

A publisher can mark an event as published or release its claim only while it still owns that claim.

### Delivery guarantees

The outbox implementation provides **at-least-once delivery**, not exactly-once delivery.

A Kafka acknowledgement may succeed while the subsequent database update fails. In that situation, the event can become available again after its lease expires and may be published more than once.

Consequently:

- Consumers must be idempotent.
- Duplicate message delivery is expected.
- Claim ownership prevents stale publishers from modifying claims owned by other workers.
- Lease expiration provides recovery when a publisher cannot release its claim.
- Exactly-once business effects must not be inferred from Kafka delivery semantics.

## Shipment Integration

Shipment Service communicates with Custom Services through HTTP when associating customs declarations.

The association workflow is:

1. A client requests that a customs declaration be associated with a shipment.
2. Shipment Service validates that the shipment exists.
3. Shipment Service retrieves the declaration from Custom Services.
4. Custom Services returns the locally registered declaration.
5. Shipment Service persists the association in its own database.

The internal lookup endpoint is:

```http
GET /api/customs-declarations/{id}
```

Custom Services remains the owner of customs declaration information, while Shipment Service owns the relationship between shipments and declarations.

After association, customs status-change events are published through Kafka. Shipment Service consumes those events and records the corresponding changes in shipment tracking history.

## Database

Custom Services uses PostgreSQL and Flyway for schema management.

The service owns the `customs` schema and its associated database objects.

Important persistence responsibilities include:

| Data | Purpose |
|---|---|
| Customs declarations | Locally registered customs declarations |
| Webhook notifications | Received Siscomex notification payloads and processing state |
| Outbox events | Pending and published asynchronous events |

Database changes must be implemented through versioned Flyway migrations.

Guidelines:

- Avoid modifying an already-applied migration.
- Create a new migration for schema changes.
- Keep database ownership within the service.
- Use database constraints to enforce data integrity.
- Avoid exposing persistence entities through REST APIs.

## Configuration

Application configuration is managed through Spring Cloud Config.

The central configuration file is:

```text
config-repo/siscomex-integration-service.properties
```

Important configuration values include:

| Property | Environment variable / default |
|---|---|
| HTTP port | `8082` |
| Database URL | `DATABASE_URL` |
| Database username | `DATABASE_USERNAME` |
| Database password | `DATABASE_PASSWORD` |
| Kafka bootstrap servers | `KAFKA_BOOTSTRAP_SERVERS` |
| Siscomex base URL | `SISCOMEX_BASE_URL` |
| Siscomex client ID | `SISCOMEX_CLIENT_ID` |
| Siscomex client secret | `SISCOMEX_CLIENT_SECRET` |
| Siscomex webhook secret | `SISCOMEX_WEBHOOK_SECRET` |
| Kafka username | `KAFKA_USERNAME` |
| Kafka password | `KAFKA_PASSWORD` |

The local Siscomex base URL defaults to the validation environment.

Sensitive configuration must be supplied through environment variables or an appropriate secrets-management mechanism.

Never commit:

- Siscomex credentials.
- Private keys or certificates.
- Authentication tokens.
- Webhook secrets.
- Kafka credentials.
- Production database credentials.

## Running Locally

The recommended development environment is the logistics platform's Docker Compose configuration.

From the repository root:

```bash
docker compose up -d --build siscomex-integration-service
```

Check the service:

```bash
docker compose ps siscomex-integration-service
```

Inspect application logs:

```bash
docker compose logs -f siscomex-integration-service
```

The service is exposed locally on:

```text
http://localhost:8082
```

Other infrastructure dependencies, including PostgreSQL, Config Server, Eureka, Kafka and Keycloak, must also be available according to the root Compose configuration.

### Building the service

From the repository root:

```bash
./mvnw -f siscomex-integration-service/pom.xml clean package
```

To compile without running tests:

```bash
./mvnw -f siscomex-integration-service/pom.xml clean package -DskipTests
```

## Testing

Run the service test suite:

```bash
./mvnw -f siscomex-integration-service/pom.xml test
```

The current test coverage includes:

- Customs declaration application behaviour.
- Siscomex notification processing.
- Already-processed notification handling.
- Notification failure recording.
- Dead-letter message handling.
- Notification replay eligibility.
- Outbox batch claiming.
- Outbox claim ownership.
- Kafka publication success and failure handling.
- Claim release and recovery behaviour.
- PostgreSQL-specific outbox claiming using Testcontainers.

The PostgreSQL integration tests exercise the actual claim SQL, including concurrent workers and expired-lease recovery.

## Current Implementation Scope

Implemented:

- [x] Customs declaration registration.
- [x] Local customs declaration retrieval.
- [x] DUIMP consultation integration boundary.
- [x] DUIMP model and diagnostic operations.
- [x] Siscomex webhook endpoint.
- [x] Webhook secret validation.
- [x] Notification persistence and duplicate protection.
- [x] Asynchronous notification processing.
- [x] Notification status tracking.
- [x] Dead-letter failure recording.
- [x] Controlled notification replay service.
- [x] Transactional outbox.
- [x] Concurrent outbox claiming and lease recovery.
- [x] Kafka event publishing.
- [x] Shipment Service event integration.
- [x] Unit and PostgreSQL integration tests.

Remaining work includes:

- [ ] Complete Siscomex credential lifecycle management.
- [ ] Complete authentication and token lifecycle management.
- [ ] Validate webhook authentication requirements against the official integration specification.
- [ ] Expand external API validation-environment verification.
- [ ] Formalise event versioning and payload contracts.
- [ ] Expand operational metrics and observability.
- [ ] Verify additional failure and recovery scenarios.

## Related Documentation

- [Logistics Platform](../README.md)
- [Shipment Service](../import-management-service/README.md)
- [API Gateway](../api-gateway/README.md)
- [Integration Roadmap](../docs/roadmap/integrations.md)
- [Siscomex Portal Único](https://portalunico.siscomex.gov.br/)
- [Siscomex Validation Environment](https://val.portalunico.siscomex.gov.br/portal/)
- [Siscomex API Documentation](https://docs.portalunico.siscomex.gov.br/)

