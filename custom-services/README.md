# Custom Services

Custom Services is the customs integration service within the Logistics Platform. It manages customs declarations and provides an integration boundary between internal logistics services and Brazil's Siscomex Portal Único.

The service is responsible for customs-related business operations, external customs communication, and publishing relevant events to other services.

## Responsibilities

- Register and manage customs declarations.
- Support DUIMP and DU-E declaration types.
- Retrieve locally registered declarations.
- Consult declaration information through Siscomex.
- Manage customs declaration status.
- Publish customs-related events for other services.
- Maintain a clear boundary between internal business operations and external government APIs.

## Architecture

Custom Services operates independently from other Spring Boot services in the logistics platform.

```text
                    API Gateway
                         |
                         v
                  Custom Services
                         |
              +----------+----------+
              |                     |
              v                     v
        PostgreSQL             Siscomex API
          (customs)          Portal Único
              |
              v
          Outbox
              |
              v
            Kafka
              |
              v
       Other Microservices
```

### Service boundaries

| Component | Responsibility |
|---|---|
| API Gateway | External HTTP entry point |
| Custom Services | Customs declaration business operations |
| PostgreSQL | Customs-owned persistent data |
| Siscomex | External customs integration |
| Kafka | Asynchronous event distribution |
| Shipment Service | Shipment lifecycle and customs associations |

Custom Services owns its customs declaration data. Other services must retrieve customs information through its API or consume published events. They must not access its database tables directly.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Application runtime |
| Spring Boot 4.2 | Application framework |
| Spring Web | REST API |
| Spring Data JPA | Persistence |
| PostgreSQL 18 | Relational database |
| Flyway | Database migrations |
| Spring Cloud Config | Centralised configuration |
| Eureka | Service discovery |
| Apache Kafka | Event-driven communication |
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

The request fields above represent the current registration contract. Additional fields may be required as the API evolves.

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

### Consult a customs declaration

`GET /api/customs-declarations/{id}/consult`

Consults declaration information through the external customs integration.

Example:

```bash
curl -i \
  "http://localhost:8082/api/customs-declarations/00000000-0000-0000-0000-000000000000/consult?version=1"
```

The consultation endpoint is distinct from local declaration retrieval:

- Local retrieval reads information already stored by Custom Services.
- Consultation communicates with the external customs integration.

External consultation results depend on Siscomex credentials, declaration availability, permissions and validation-environment behaviour.

## Shipment Integration

Shipment Service integrates with Custom Services through HTTP.

The association workflow is:

1. A client requests that a customs declaration be associated with a shipment.
2. Shipment Service validates that the shipment exists.
3. Shipment Service requests the declaration from Custom Services.
4. Custom Services returns the locally registered declaration.
5. Shipment Service persists the association in its own database.

Example internal request:

```http
GET /api/customs-declarations/{id}
```

Custom Services remains the owner of customs declaration information, while Shipment Service owns the relationship between shipments and declarations.

## External Integration: Siscomex

Custom Services provides the integration boundary for communication with Brazil's Siscomex Portal Único.

The integration must account for:

- Authentication and credential lifecycle.
- Certificate-based communication where required.
- External API request and response handling.
- Declaration consultation.
- External status synchronisation.
- Authentication expiry and revocation.
- External service availability.
- Request timeouts and recoverable failures.

Official resources:

- [Siscomex Portal Único](https://portalunico.siscomex.gov.br/)
- [Siscomex Validation Environment](https://val.portalunico.siscomex.gov.br/portal/)
- [Siscomex API Documentation](https://docs.portalunico.siscomex.gov.br/)

The validation environment should be used for integration development before relying on production operations.

## Event-Driven Communication

Custom Services uses Kafka as the asynchronous communication mechanism between services.

The intended event flow is:

```text
Custom Services
      |
      v
Database Transaction
      |
      +---- Business Data
      |
      +---- Outbox Event
                  |
                  v
             Outbox Publisher
                  |
                  v
                Kafka
                  |
          +-------+-------+
          |               |
          v               v
    Shipment Service   Other Consumers
```

The outbox pattern ensures that business changes and their corresponding event records are persisted within the same database transaction.

Consumers should be designed to handle duplicate deliveries and recoverable processing failures.

## Database

Custom Services uses PostgreSQL and Flyway for schema management.

The service owns its customs schema and associated database objects.

Database changes must be implemented through versioned Flyway migrations.

Guidelines:

- Avoid modifying an already-applied migration.
- Create a new migration for schema changes.
- Keep database ownership within the service.
- Use database constraints to enforce data integrity.
- Avoid exposing persistence entities through REST APIs.

## Configuration

Application configuration is managed through Spring Cloud Config.

The service requires its application configuration and infrastructure dependencies to be available in the local environment.

Sensitive configuration must be provided through environment variables or an appropriate secrets-management mechanism.

Never commit:

- Siscomex credentials.
- Private keys or certificates.
- Authentication tokens.
- Database production credentials.
- Other sensitive integration configuration.

## Running Locally

The recommended development environment is the logistics platform's Docker Compose configuration.

From the repository root:

```bash
docker compose -f compose.yml up -d --build custom-services
```

Check the service:

```bash
docker compose -f compose.yml ps custom-services
```

Inspect application logs:

```bash
docker compose -f compose.yml logs -f custom-services
```

The service is exposed locally on port `8082`.

Other infrastructure dependencies, including PostgreSQL, Config Server, Eureka and Kafka, must also be available according to the root Compose configuration.

### Building the service

From the repository root:

```bash
./mvnw -f custom-services/pom.xml clean package
```

To compile without running tests:

```bash
./mvnw -f custom-services/pom.xml clean package -DskipTests
```

## Development and Quality Guidelines

- Keep customs business rules within Custom Services.
- Keep external Siscomex communication behind dedicated integration adapters.
- Validate incoming requests at the API boundary.
- Use explicit application and domain models.
- Keep persistence entities separate from API response models.
- Handle external HTTP failures explicitly.
- Avoid logging credentials and sensitive information.
- Use database transactions for related persistence operations.
- Use idempotent event consumers.
- Document changes to API contracts and event schemas.

## Roadmap

The integration roadmap is maintained separately:

[`docs/roadmap/integrations.md`](../docs/roadmap/integrations.md)

Planned areas include:

- Siscomex credential management.
- Authentication and token lifecycle.
- Customs API operations.
- Declaration status synchronisation.
- Kafka event publishing and consumption.
- Resilience and operational visibility.
- Integration testing and CI/CD.

## Project Status

Custom Services is under active development.

The service already supports customs declaration registration, local retrieval, external consultation and integration with Shipment Service.

Further work is focused on strengthening the Siscomex integration, event-driven communication, security, reliability and operational visibility.
