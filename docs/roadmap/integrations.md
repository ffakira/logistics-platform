# Logistics Platform Integration Roadmap

**Status:** In progress  
**Created:** 2026-12-11  
**Target for first milestone:** 2026-12-15

## 1. Objective

Build a production-oriented logistics integration platform connecting internal microservices with external customs systems, particularly Brazil's Siscomex Portal Único.

The goal is to demonstrate practical engineering capabilities in:

- Distributed systems and microservice architecture.
- External REST API integrations.
- Secure credential and authentication management.
- Event-driven communication.
- Data consistency and idempotency.
- Resilience and fault tolerance.
- Observability and auditability.
- Automated integration testing and CI/CD.

This roadmap is the source of truth for integration development. Tasks should be marked complete only after implementation and verification.

---

## 2. Current Architecture

### Services

| Component | Responsibility |
|---|---|
| API Gateway | External API entry point |
| Shipment Service | Shipment lifecycle and shipment-related data |
| Custom Services | Customs declarations and customs operations |
| Config Server | Centralised application configuration |
| Eureka | Service discovery |
| PostgreSQL | Persistent application data |
| Kafka | Asynchronous inter-service communication |

### Integration principles

1. Each service owns its database tables and business data.
2. Services communicate through explicit APIs or asynchronous events.
3. No service directly accesses another service's tables.
4. External integrations must handle timeouts, failures and authentication expiry.
5. Operations must be observable and auditable.
6. Repeated requests and events must not create duplicate business operations.

---

## 3. Phase 1: Shipment and Customs Integration

**Priority:** Critical  
**Status:** In progress

### 3.1 Customs declaration association

- [x] Implement customs declaration lookup by ID in Custom Services.
- [x] Implement customs declaration lookup client in Shipment Service.
- [x] Validate shipment existence before association.
- [x] Validate customs declaration existence through HTTP.
- [x] Persist shipment/customs declaration association.
- [x] Enforce duplicate association protection.
- [x] Return `201 Created` for successful association.
- [x] Return `404 Not Found` for missing declarations.
- [x] Return `409 Conflict` for duplicate associations.
- [ ] Verify missing shipment handling.
- [ ] Verify customs service unavailable handling.

### 3.2 Association retrieval

Implement:

`GET /api/shipments/{trackingNumber}/customs-declarations`

- [ ] Add repository query for associations by shipment.
- [ ] Add application service for association retrieval.
- [ ] Add response DTO.
- [ ] Add controller endpoint.
- [ ] Handle shipments without associated declarations.
- [ ] Verify results using HTTP requests.

### 3.3 Customs consultation

- [ ] Review existing Siscomex consultation implementation.
- [ ] Define the internal customs consultation workflow.
- [ ] Retrieve declaration information from Siscomex.
- [ ] Persist consultation results and timestamps.
- [ ] Track consultation failures.
- [ ] Define how declaration status changes are represented.
- [ ] Verify the workflow using the validation environment.

**Acceptance criteria**

A client can retrieve a shipment and its associated customs declarations. Customs information is retrieved through Custom Services, without direct database access between services.

---

## 4. Phase 2: Siscomex Credential Management

**Priority:** High  
**Dependency:** Phase 1

### 4.1 Credential configuration

- [ ] Understand the Siscomex API credential-generation workflow.
- [ ] Identify required credentials, certificates and profiles.
- [ ] Define the integration configuration domain model.
- [ ] Implement secure credential persistence.
- [ ] Encrypt sensitive credentials at rest.
- [ ] Prevent credentials from appearing in application logs.
- [ ] Support credential expiration.
- [ ] Support credential revocation.
- [ ] Validate configuration before enabling an integration.

### 4.2 Integration ownership

- [ ] Define how integrations are associated with companies.
- [ ] Define credential ownership and access boundaries.
- [ ] Implement integration configuration endpoints.
- [ ] Implement integration activation and deactivation.
- [ ] Document credential rotation procedures.

**Acceptance criteria**

An authorised operator can configure and manage a Siscomex integration without exposing sensitive credentials through APIs, logs or database queries.

---

## 5. Phase 3: Siscomex Authentication

**Priority:** Critical  
**Dependency:** Phase 2

### 5.1 Authentication lifecycle

- [ ] Document the official Siscomex authentication protocol.
- [ ] Implement certificate-based TLS authentication where required.
- [ ] Implement the authentication request.
- [ ] Parse and securely manage authentication tokens.
- [ ] Handle CSRF tokens where required by the API.
- [ ] Track token expiration.
- [ ] Reauthenticate when credentials or tokens expire.
- [ ] Handle revoked or invalid credentials.
- [ ] Avoid unnecessary concurrent authentication requests.

### 5.2 Authentication resilience

- [ ] Define authentication timeout policies.
- [ ] Handle temporary authentication failures.
- [ ] Prevent infinite authentication retry loops.
- [ ] Log authentication failures without exposing secrets.
- [ ] Implement authentication health checks.

**Acceptance criteria**

Custom Services can authenticate with the Siscomex validation environment, manage the authentication lifecycle and recover from expected authentication failures.

---

## 6. Phase 4: Customs API Integration

**Priority:** Critical  
**Dependency:** Phase 3

### 6.1 External API client

- [ ] Define a dedicated Siscomex integration client.
- [ ] Centralise external API configuration.
- [ ] Configure connection and response timeouts.
- [ ] Standardise external HTTP error handling.
- [ ] Preserve relevant external error codes and request identifiers.
- [ ] Implement request correlation.
- [ ] Avoid leaking credentials and sensitive payloads.

### 6.2 Customs operations

- [ ] Implement declaration consultation.
- [ ] Support relevant DUIMP operations.
- [ ] Support relevant DU-E operations.
- [ ] Implement access-key-related operations where supported by the official API.
- [ ] Map external responses into internal domain models.
- [ ] Validate external response data.
- [ ] Persist external references and consultation history.
- [ ] Handle declarations that cannot be found.
- [ ] Handle unavailable external services.

### 6.3 Synchronisation

- [ ] Define which external statuses must be synchronised.
- [ ] Implement status comparison.
- [ ] Detect meaningful status changes.
- [ ] Persist status history.
- [ ] Prevent stale responses from overwriting newer information.
- [ ] Define scheduled consultation policies.

**Acceptance criteria**

Custom Services can perform supported customs operations through the official API and maintain an accurate internal representation of external declaration information.

---

## 7. Phase 5: Event-Driven Integration

**Priority:** High  
**Dependency:** Phase 1 and Phase 4

### 7.1 Event publishing

- [ ] Review existing customs event and outbox implementation.
- [ ] Define event naming conventions.
- [ ] Define event versioning.
- [ ] Define event payload contracts.
- [ ] Publish customs declaration registration events.
- [ ] Publish customs status change events.
- [ ] Publish customs consultation failure events where useful.
- [ ] Ensure database changes and outbox records are transactionally consistent.

### 7.2 Shipment Service consumers

- [ ] Implement customs event consumer.
- [ ] Validate incoming event payloads.
- [ ] Associate events with the correct shipment or declaration.
- [ ] Update shipment-related customs information.
- [ ] Implement idempotent event processing.
- [ ] Handle duplicate events.
- [ ] Handle out-of-order events.
- [ ] Handle consumer failures and retries.

### 7.3 Reliability

- [ ] Define retry policies.
- [ ] Configure dead-letter handling.
- [ ] Implement failed-event investigation procedures.
- [ ] Support safe event replay.
- [ ] Monitor consumer lag.
- [ ] Document delivery guarantees and limitations.

**Acceptance criteria**

Custom Services can publish customs events and Shipment Service can consume them reliably without duplicating business operations or losing recoverable events.

---

## 8. Phase 6: Resilience and Operational Visibility

**Priority:** High  
**Dependency:** Phases 3, 4 and 5

### 8.1 Resilience

- [ ] Define timeout policies for internal HTTP calls.
- [ ] Implement bounded retries with backoff.
- [ ] Prevent retries for non-recoverable errors.
- [ ] Evaluate circuit breakers for external integrations.
- [ ] Handle temporary Siscomex unavailability.
- [ ] Provide a way to retry failed operations safely.
- [ ] Ensure repeated operations remain idempotent.

### 8.2 Observability

- [ ] Introduce correlation IDs across services.
- [ ] Standardise structured logging.
- [ ] Record external API request identifiers.
- [ ] Record integration operation outcomes.
- [ ] Expose integration health information.
- [ ] Track authentication failures.
- [ ] Track external API response times.
- [ ] Track Kafka consumer failures and lag.
- [ ] Define useful operational metrics.

### 8.3 Audit trail

- [ ] Record important customs integration operations.
- [ ] Record operation timestamps.
- [ ] Record the initiating system or authorised actor.
- [ ] Record external references.
- [ ] Preserve failure information for investigation.
- [ ] Ensure sensitive credentials and data are excluded.

**Acceptance criteria**

An operator can identify failed integrations, understand why they failed and safely retry recoverable operations.

---

## 9. Phase 7: Integration Testing and Delivery

**Priority:** High  
**Dependency:** All previous phases

### 9.1 Automated testing

- [ ] Test internal HTTP client behaviour.
- [ ] Test external API response mapping.
- [ ] Test authentication failures.
- [ ] Test credential expiration.
- [ ] Test timeout and unavailable-service scenarios.
- [ ] Test duplicate requests.
- [ ] Test Kafka event processing.
- [ ] Test event replay and idempotency.
- [ ] Test database transaction boundaries.
- [ ] Add integration tests using the local Docker environment.

### 9.2 CI/CD

- [ ] Configure GitHub Actions for each Spring Boot service.
- [ ] Run Maven compilation and unit tests.
- [ ] Run integration tests where appropriate.
- [ ] Build Docker images.
- [ ] Validate database migrations.
- [ ] Ensure pull requests cannot merge with failing quality gates.

### 9.3 Documentation

- [ ] Document service responsibilities.
- [ ] Document integration architecture.
- [ ] Document API contracts.
- [ ] Document event schemas.
- [ ] Document authentication procedures.
- [ ] Document failure and recovery procedures.
- [ ] Add architecture decision records.
- [ ] Document local development and deployment.

**Acceptance criteria**

The project can be built, tested and started consistently. Another developer can understand the architecture and reproduce the documented integration workflows.

---

## 10. First Milestone: Tuesday, 15 December 2026

**Objective:** Complete a functional customs-to-shipment integration vertical slice.

### Friday, 11 December

- [x] Implement customs declaration association.
- [x] Verify successful association.
- [x] Verify duplicate protection.
- [x] Verify missing declaration handling.

### Saturday, 12 December

- [ ] Complete association retrieval endpoint.
- [ ] Verify missing shipment handling.
- [ ] Verify unavailable customs service handling.
- [ ] Review existing customs consultation implementation.
- [ ] Verify declaration consultation.

### Sunday, 13 December

- [ ] Review existing Kafka outbox implementation.
- [ ] Define customs event contracts.
- [ ] Implement shipment customs event consumer.
- [ ] Verify event processing and idempotency.

### Monday, 14 December

- [ ] Review credential and authentication handling.
- [ ] Improve HTTP timeout and retry behaviour.
- [ ] Add correlation IDs and structured logs.
- [ ] Verify integration failure scenarios.

### Tuesday, 15 December

- [ ] Run the complete Docker Compose environment.
- [ ] Execute the end-to-end workflow.
- [ ] Verify database consistency.
- [ ] Document architecture and API contracts.
- [ ] Record remaining limitations and next milestones.

**Important:** Actual Siscomex operations depend on validation-environment access, valid credentials, certificates and API permissions. A locally simulated response must never be presented as a successful real Siscomex operation.

---

## 11. Definition of Done

A roadmap item can be marked complete when:

1. The implementation exists in the repository.
2. The relevant application builds successfully.
3. The required automated tests pass.
4. The behaviour has been verified.
5. Error scenarios have been considered.
6. API or event contracts are documented where applicable.
7. No credentials or sensitive information are exposed.
8. The implementation respects service ownership boundaries.

## 12. Development Rules

- Prefer completing vertical slices over starting multiple unfinished features.
- Inspect the existing codebase before introducing new abstractions.
- Avoid creating additional microservices without a clear business or architectural reason.
- Keep business rules in the appropriate application/domain layers.
- Keep external API details behind integration adapters.
- Prefer explicit contracts between services.
- Use database constraints to enforce data integrity.
- Never assume an external API operation succeeded without verifying its response.
- Update this roadmap as implementation progresses.
- Record significant architectural decisions in ADRs.

---

## 13. Progress Tracking

Update this document whenever a milestone is completed.

| Phase | Status |
|---|---|
| Shipment and Customs Integration | In progress |
| Credential Management | Not started |
| Siscomex Authentication | Not started |
| Customs API Integration | In progress |
| Event-Driven Integration | Pending review |
| Resilience and Observability | Not started |
| Testing and Delivery | In progress |

**Long-term objective:** Deliver a demonstrable logistics platform with reliable internal services and a secure, resilient integration with Brazil's customs infrastructure.
