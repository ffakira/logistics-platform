

# API Gateway

The API Gateway is the external HTTP entry point for the Logistics Platform. It uses Spring Cloud Gateway WebFlux to route requests to backend services through Eureka service discovery and Spring Cloud LoadBalancer.

It also has OAuth2 Resource Server configuration for validating JWT access tokens issued by Keycloak.

## Responsibilities

- Provide a single HTTP entry point for client requests.
- Route requests to backend services using logical service names.
- Resolve service instances through Eureka.
- Distribute requests through Spring Cloud LoadBalancer.
- Validate JWT access tokens using the configured OAuth2 issuer and JWK endpoint.
- Retrieve routing and infrastructure configuration from Spring Cloud Config Server.
- Expose health, application information and gateway management endpoints.

## Architecture

```mermaid
flowchart TD
    Client["HTTP Client"]
    Keycloak["Keycloak"]
    Gateway["API Gateway :8080"]
    Eureka["Eureka :8761"]
    Shipment["Shipment Service :8081"]
    Customs["Custom Services :8082"]

    Client -->|"Access token"| Gateway
    Client -.->|"Authenticate"| Keycloak
    Gateway -.->|"JWT validation"| Keycloak

    Gateway -->|"Resolve service instances"| Eureka
    Eureka -->|"Available instances"| Gateway

    Gateway -->|"/api/shipments/**"| Shipment
    Gateway -->|"/api/webhooks/siscomex/**"| Customs
    Gateway -->|"/api/customs-declarations/**"| Customs
    Gateway -->|"/api/admin/**"| Customs
```

The gateway uses logical service identifiers rather than fixed backend container addresses. Eureka provides service instances, while Spring Cloud LoadBalancer selects an available destination.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Runtime |
| Spring Boot 4.2.0 | Application framework |
| Spring Cloud 2026.0.0 | Distributed application infrastructure |
| Spring Cloud Gateway WebFlux | Reactive API gateway |
| Spring Cloud LoadBalancer | Client-side load balancing |
| Netflix Eureka Client | Service discovery |
| Spring Cloud Config Client | Externalised configuration |
| Spring Security OAuth2 Resource Server | JWT validation |
| Spring Boot Actuator | Health and operational endpoints |
| Maven | Build and dependency management |

## Project Structure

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

Gateway route definitions and central security properties are maintained in the configuration repository rather than hardcoded in application classes.

## Routing Configuration

The current route definitions are maintained in:

```text
config-repo/api-gateway.properties
```

### Configured routes

| Route ID | Path predicate | Destination |
|---|---|---|
| `import-management-service` | `/api/shipments/**` | `lb://import-management-service` |
| `siscomex-integration-service-webhooks` | `/api/webhooks/siscomex/**` | `lb://siscomex-integration-service` |
| `siscomex-integration-service-declarations` | `/api/customs-declarations/**` | `lb://siscomex-integration-service` |
| `siscomex-integration-service-admin` | `/api/admin/**` | `lb://siscomex-integration-service` |

The `lb://` scheme instructs Spring Cloud Gateway to resolve the destination through Spring Cloud LoadBalancer.

The gateway forwards the original request path. No path rewriting is configured for these routes.

The route predicates match paths rather than individual HTTP methods. The destination service remains responsible for endpoint-level method handling and business validation.

### Example requests

Register a shipment:

```http
POST /api/shipments
```

Retrieve a shipment:

```http
GET /api/shipments/{trackingNumber}
```

Associate a customs declaration:

```http
POST /api/shipments/{trackingNumber}/customs-declarations
```

Receive a Siscomex webhook:

```text
/api/webhooks/siscomex/**
```

Retrieve a customs declaration:

```http
GET /api/customs-declarations/{id}
```

Administrative operations are routed through:

```text
/api/admin/**
```

The exact HTTP operations supported by each destination are defined by its controllers.

## Security

Keycloak provides identity and access management for the platform.

The gateway's central configuration includes OAuth2 Resource Server JWT properties:

```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8180/realms/logistics
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://keycloak:8080/realms/logistics/protocol/openid-connect/certs
```

The issuer URI identifies the expected token issuer. The JWK set URI provides the public signing keys used for token signature validation.

The local and Docker addresses differ intentionally:

- `localhost:8180` is the host-facing Keycloak address.
- `keycloak:8080` is the Keycloak address inside the Docker Compose network.

### Authentication flow

1. A client authenticates with Keycloak.
2. Keycloak issues an access token.
3. The client includes the token in the `Authorization` header.
4. The gateway's resource-server security configuration validates the token.
5. The request is routed to the selected backend service.

Example:

```http
GET /api/shipments/TRK-2026-000001
Authorization: Bearer <access-token>
```

Backend services also have their own security configuration. Gateway authentication does not replace service-to-service authentication.

### Service-to-service authentication

Shipment Service uses OAuth2 client credentials when communicating with Custom Services.

This keeps internal service authentication separate from external client authentication.

## Configuration

The gateway uses Spring Cloud Config Client to retrieve centralised configuration.

### Local configuration

`src/main/resources/application.properties`:

```properties
spring.application.name=api-gateway
server.port=8080

spring.config.import=optional:configserver:http://localhost:8888

eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

### Central configuration

`config-repo/api-gateway.properties` contains:

- HTTP server port.
- Eureka service registry address.
- Gateway route definitions.
- Actuator endpoint exposure.
- Gateway management access configuration.
- OAuth2 Resource Server JWT issuer and JWK configuration.

The Eureka URL supports an environment-variable override:

```text
EUREKA_URL
```

In Docker Compose, the gateway connects to:

```text
http://config-server:8888
http://discovery-server:8761/eureka/
```

## Running Locally

The gateway depends on Config Server and Eureka for its normal platform integration.

Start the infrastructure services from the repository root:

```bash
docker compose up -d discovery-server config-server
```

Keycloak must also be available when testing JWT authentication.

Run the gateway:

```bash
cd api-gateway
./mvnw spring-boot:run
```

The gateway listens on:

```text
http://localhost:8080
```

Alternatively, build the application:

```bash
./mvnw -B clean package
```

Run the generated JAR:

```bash
java -jar target/api-gateway-0.0.1-SNAPSHOT.jar
```

The Config Server, Eureka Server and, when validating JWTs, Keycloak must be reachable through their configured addresses.

## Running with Docker Compose

From the repository root:

```bash
docker compose up -d api-gateway
```

Docker Compose starts the gateway and its declared infrastructure dependencies.

The gateway is exposed on port `8080`.

Check the container:

```bash
docker compose ps api-gateway
```

Inspect its logs:

```bash
docker compose logs -f api-gateway
```

## Actuator Endpoints

The central configuration exposes the following Actuator endpoints:

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Application health |
| `/actuator/info` | Application information |
| `/actuator/gateway` | Gateway route and operational information |

Gateway management access is configured as read-only.

Check application health:

```bash
curl http://localhost:8080/actuator/health
```

Inspect configured gateway routes:

```bash
curl http://localhost:8080/actuator/gateway/routes
```

These endpoints are intended for development and operational inspection. Production deployment must apply an explicit management endpoint security and network access policy.

## Service Discovery and Load Balancing

The gateway uses logical service identifiers:

```text
lb://import-management-service
lb://siscomex-integration-service
```

The `lb://` scheme instructs Spring Cloud Gateway to resolve the destination through Spring Cloud LoadBalancer.

Eureka provides the available service instances. This separates routing configuration from the physical location of backend instances.

The gateway therefore does not need hardcoded import-management-service or siscomex-integration-service container addresses.

## Current Scope

Implemented:

- [x] Spring Cloud Gateway WebFlux application.
- [x] Eureka service discovery client.
- [x] Spring Cloud LoadBalancer integration.
- [x] Spring Cloud Config integration.
- [x] Shipment service route.
- [x] Siscomex webhook route.
- [x] Customs declaration route.
- [x] Administrative API route.
- [x] OAuth2 Resource Server JWT configuration.
- [x] Keycloak issuer and JWK configuration.
- [x] Actuator health and gateway endpoint exposure.
- [x] Docker Compose integration.

Remaining improvements:

- [ ] Rate limiting and request throttling.
- [ ] Centralised API versioning.
- [ ] Explicit CORS policy management.
- [ ] Request correlation and distributed tracing.
- [ ] Circuit breaker and gateway-level retry policies.
- [ ] Production-grade management endpoint security.
- [ ] Additional gateway-level security policies and automated security tests.

## Future Improvements

Potential enhancements include:

1. **Traffic management:** Add rate limiting and request throttling.
2. **Resilience:** Introduce circuit breakers and carefully scoped retry policies.
3. **Observability:** Add distributed tracing and correlation IDs across service boundaries.
4. **API versioning:** Establish a consistent versioning strategy for external API consumers.
5. **Operational security:** Restrict management endpoints and define production network access policies.

These are planned improvements, not existing gateway capabilities.

## Related Documentation

- [Logistics Platform](../README.md)
- [Discovery Server](../discovery-server/README.md)
- [Config Server](../config-server/README.md)
- [Shipment Service](../import-management-service/README.md)
- [Custom Services](../siscomex-integration-service/README.md)
