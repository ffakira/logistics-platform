# Logistics Platform Integration Roadmap

**Status:** In progress  
**Last updated:** 2026-12-13  
**Target for first milestone:** 2026-12-15

## 1. Objective

Build a production-oriented logistics integration platform connecting internal microservices with external customs systems, particularly Brazil's Siscomex Portal Único.

The project demonstrates practical engineering capabilities in:

- Distributed systems and microservice architecture.
- External REST API integrations.
- Secure credential and authentication management.
- Event-driven communication.
- Data consistency and idempotency.
- Resilience and fault tolerance.
- Observability and auditability.
- Automated testing and CI/CD.

This roadmap is the source of truth for integration development. Tasks should be marked complete only after implementation and verification.

---

## 2. Current Architecture

### Services and infrastructure

| Component | Responsibility |
|---|---|
| API Gateway | External API entry point |
| Shipment Service | Shipment lifecycle and shipment-related data |
| Custom Services | Customs declarations and customs operations |
| Config Server | Centralised application configuration |
| Eureka | Service discovery |
| PostgreSQL | Persistent application data |
| Kafka | Asynchronous inter-service communication |
| Keycloak | Identity and access management |

### Integration principles

1. Each service owns its database tables and business data.
2. Services communicate through explicit APIs or asynchronous events.
3. No service directly accesses another service's tables.
4. External integrations must handle timeouts, failures and authentication expiry.
5. Operations must be observable and auditable.
6. Repeated requests and events must not create duplicate business operations.
7. Message delivery guarantees and recovery behaviour must be explicit.

---

## 3. Phase 1: Shipment and Customs Integration

**Priority:** Critical  
**Status:** Implemented, with additional failure-path verification pending.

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

### 3.2 Association retrieval

- [x] Implement repository query for associations by shipment.
- [x] Implement application service for association retrieval.
- [x] Implement response DTO for customs declaration associations.
- [x] Include associated customs declarations in the shipment response.
- [x] Retrieve shipment and its customs associations through a single endpoint.

Endpoint:

```http
GET /api/shipments/{trackingNumber}
```

The endpoint returns the shipment details together with its associated customs declarations in the `customsDeclarations` response property.

There is no separate `GET /api/shipments/{trackingNumber}/customs-declarations` endpoint in the current implementation.

### Remaining verification

- [ ] Verify missing shipment handling.
- [ ] Verify customs service unavailable handling during association creation.
- [ ] Verify retrieval with multiple associated declarations.
- [ ] Verify retrieval when no declarations are associated.
- [ ] Verify the shipment response remains consistent when customs associations are present.

**Acceptance criteria**

A client can retrieve a shipment and its associated customs declarations through `GET /api/shipments/{trackingNumber}`.

Customs declaration information is owned by Custom Services. Shipment Service stores association metadata and retrieves declaration information through the internal service API during association creation. No direct database access occurs between services.

---

## 4. Phase 2: Siscomex Credential Management

**Priority:** High  
**Status:** Not started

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
**Status:** Not started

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
**Status:** Partially implemented

### 6.1 External API client

- [ ] Define a dedicated Siscomex integration client.
- [ ] Centralise external API configuration.
- [ ] Configure connection and response timeouts.
- [ ] Standardise external HTTP error handling.
- [ ] Preserve relevant external error codes and request identifiers.
- [ ] Implement request correlation.
- [ ] Avoid leaking credentials and sensitive payloads.

### 6.2 Customs operations

- [x] Implement customs declaration domain and persistence.
- [x] Implement customs declaration lookup by ID.
- [ ] Implement declaration consultation against the official Siscomex API.
- [ ] Support relevant DUIMP operations.
- [ ] Support relevant DU-E operations.
- [ ] Implement access-key-related operations where supported by the official API.
- [ ] Map external responses into internal domain models.
- [ ] Validate external response data.
- [ ] Persist external references and consultation history.
- [ ] Handle declarations that cannot be found.
- [ ] Handle unavailable external services.

### 6.3 Webhook intake and synchronisation

- [x] Implement Siscomex webhook notification persistence.
- [x] Implement duplicate notification protection using event hashes.
- [x] Persist incoming notifications with an initial `RECEIVED` status.
- [x] Process notifications asynchronously.
- [x] Mark successfully processed notifications as `PROCESSED`.
- [x] Record failed notifications and dead-letter information.
- [x] Support controlled replay of eligible failed notifications.
- [ ] Validate webhook authentication and signature requirements against the official integration specification.
- [ ] Verify behaviour against the Siscomex validation environment.

**Acceptance criteria**

Custom Services can receive and process customs notifications while preserving notification history and supporting recovery from processing failures. Outbound consultation and authentication remain separate unfinished capabilities.

---

## 7. Phase 5: Event-Driven Integration

**Priority:** High  
**Dependency:** Phase 1 and Phase 4  
**Status:** Core implementation complete

### 7.1 Event publishing

- [x] Implement transactional customs outbox persistence.
- [x] Implement outbox event claiming.
- [x] Use PostgreSQL `FOR UPDATE SKIP LOCKED` for concurrent claim operations.
- [x] Implement claim ownership using claim identifiers.
- [x] Implement claim leases and expired-lease recovery.
- [x] Publish outbox events to Kafka.
- [x] Mark events as published after successful Kafka acknowledgement.
- [x] Release claims after publication failures where possible.
- [x] Stop processing the current batch after a publication failure.
- [ ] Formalise event naming conventions.
- [ ] Formalise event versioning.
- [ ] Document all event payload contracts.

### 7.2 Shipment Service consumers

- [x] Implement customs declaration status event consumer.
- [x] Process customs status changes in Shipment Service.
- [x] Associate events with the correct shipment and declaration.
- [x] Implement domain-level duplicate event detection.
- [x] Prevent duplicate tracking events using external event identifiers.
- [x] Verify repeated processing of the same event.
- [ ] Define and implement out-of-order event handling.
- [ ] Verify consumer behaviour under concurrent delivery.

### 7.3 Notification reliability

- [x] Implement duplicate webhook notification protection.
- [x] Implement notification processing status tracking.
- [x] Implement dead-letter notification handling.
- [x] Preserve failure reasons for investigation.
- [x] Implement controlled notification replay.
- [x] Verify replay eligibility and failure handling.

### 7.4 Reliability verification

- [x] Test outbox claim and ownership behaviour.
- [x] Test expired lease recovery.
- [x] Test concurrent outbox workers against PostgreSQL.
- [x] Test publication failure and claim release.
- [x] Test lost claim ownership.
- [x] Test consumer idempotency.
- [x] Run full Custom Services test suite.
- [x] Run full Shipment Service test suite.
- [x] Validate the end-to-end customs-to-shipment event flow.

### Delivery guarantees and limitations

The current outbox implementation provides **at-least-once delivery**, not exactly-once delivery.

A Kafka acknowledgement can succeed while the subsequent database update fails. In that situation, the outbox event can be reclaimed and published again after its lease expires.

Consequently:

- Consumers must remain idempotent.
- Duplicate message delivery is expected and must be safe.
- Claim ownership prevents stale publishers from modifying another publisher's claim.
- Lease expiration provides recovery when a publisher cannot release its claim.
- Exactly-once business effects are enforced at the consumer's persistence boundary, not assumed from Kafka delivery semantics.

**Acceptance criteria**

Custom Services can publish customs events and Shipment Service can consume them without duplicating business operations. Recoverable publication and notification failures can be investigated and retried.

---

## 8. Phase 6: Resilience and Operational Visibility

**Priority:** High  
**Dependency:** Phases 3, 4 and 5  
**Status:** Pending

### 8.1 Resilience

- [ ] Define timeout policies for internal HTTP calls.
- [ ] Implement bounded retries with backoff.
- [ ] Prevent retries for non-recoverable errors.
- [ ] Evaluate circuit breakers for external integrations.
- [ ] Handle temporary Siscomex unavailability.
- [ ] Provide a way to retry failed operations safely.
- [ ] Ensure repeated operations remain idempotent.
- [ ] Define operational policies for abandoned outbox events and repeatedly failing messages.

### 8.2 Observability

- [ ] Introduce correlation IDs across services.
- [ ] Standardise structured logging.
- [ ] Record external API request identifiers.
- [ ] Record integration operation outcomes.
- [ ] Expose integration health information.
- [ ] Track authentication failures.
- [ ] Track external API response times.
- [ ] Track Kafka consumer failures and lag.
- [ ] Track outbox backlog and publication failures.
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
**Status:** In progress

### 9.1 Automated testing

- [x] Test shipment and customs association behaviour.
- [x] Test customs notification processing.
- [x] Test dead-letter notification handling.
- [x] Test notification replay.
- [x] Test outbox publisher behaviour.
- [x] Test outbox claim ownership and recovery.
- [x] Test PostgreSQL-specific outbox SQL using Testcontainers.
- [x] Test shipment consumer idempotency.
- [x] Run full Custom Services test suite.
- [x] Run full Shipment Service test suite.
- [ ] Test external API response mapping.
- [ ] Test authentication failures.
- [ ] Test credential expiration.
- [ ] Test timeout and unavailable-service scenarios.
- [ ] Test out-of-order event handling.
- [ ] Expand end-to-end failure and recovery verification.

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

- [x] Implement association retrieval.
- [x] Implement customs declaration lookup.
- [ ] Verify unavailable customs service handling.
- [ ] Review outbound customs consultation requirements.

### Sunday, 13 December

- [x] Implement customs notification processing.
- [x] Implement customs event publishing through the outbox.
- [x] Implement Shipment Service event consumer.
- [x] Verify event processing and idempotency.
- [x] Verify outbox recovery and PostgreSQL claim behaviour.
- [x] Verify dead-letter handling and replay.
- [x] Run full Custom Services and Shipment Service test suites.

### Monday, 14 December

- [ ] Review credential and authentication requirements.
- [ ] Improve HTTP timeout and retry behaviour.
- [ ] Review correlation IDs and structured logs.
- [ ] Verify integration failure scenarios.
- [ ] Review event contracts and delivery guarantees.

### Tuesday, 15 December

- [ ] Run the complete Docker Compose environment.
- [x] Validate the customs-to-shipment event flow.
- [ ] Verify database consistency across the workflow.
- [ ] Finalise architecture and API documentation.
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

| Phase | Status |
|---|---|
| Shipment and Customs Integration | Implemented, verification pending |
| Credential Management | Not started |
| Siscomex Authentication | Not started |
| Customs API Integration | Partially implemented |
| Event-Driven Integration | Core implementation complete |
| Resilience and Observability | Pending |
| Testing and Delivery | In progress |

**Long-term objective:** Deliver a demonstrable logistics platform with reliable internal services and a secure, resilient integration with Brazil's customs infrastructure.
