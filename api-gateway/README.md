# API Gateway

The API Gateway is the external HTTP entry point for the Logistics Platform. It uses Spring Cloud Gateway (WebFlux) to route incoming requests to registered backend services through Eureka service discovery and Spring Cloud LoadBalancer.

## Responsibilities

- Provide a single HTTP entry point for client requests.
- Route requests to backend services using logical service names.
- Resolve service instances through Eureka.
- Distribute requests through Spring Cloud LoadBalancer.
- Expose gateway and application health information through Spring Boot Actuator.
- Retrieve routing and infrastructure configuration from Spring Cloud Config Server.

## Architecture

```mermaid
flowchart TD
    Client[HTTP Client]
    Gateway[API Gateway :8080]
    Eureka[Eureka Discovery Server :8761]
    Shipment[Shipment Service :8081]

    Client -->|/api/shipments/**| Gateway
    Gateway -->|Resolve shipment-service| Eureka
    Eureka -->|Available instances| Gateway
    Gateway -->|Load-balanced HTTP request| Shipment
```

The gateway resolves `shipment-service` through Eureka rather than depending on a fixed backend hostname or IP address.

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
| Spring Boot Actuator | Health and operational endpoints |
| Maven | Build and dependency management |

## Project Structure

```text
api-gateway/
├── .mvn/
├── src/
│   ├── main/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
├── mvnw
├── mvnw.cmd
└── pom.xml
```

Gateway route definitions are maintained in the central configuration repository rather than hardcoded in application classes.

## Routing Configuration

The current route is defined in `config-repo/api-gateway.properties`:

```properties
spring.cloud.gateway.server.webflux.routes[0].id=shipment-service
spring.cloud.gateway.server.webflux.routes[0].uri=lb://shipment-service
spring.cloud.gateway.server.webflux.routes[0].predicates[0]=Path=/api/shipments/**
```

| Property | Value | Description |
|---|---|---|
| Route ID | `shipment-service` | Identifies the gateway route |
| Destination | `lb://shipment-service` | Resolves the service through Spring Cloud LoadBalancer |
| Predicate | `/api/shipments/**` | Matches shipment API requests |

### Available Route

| Method | Gateway path | Destination |
|---|---|---|
| `POST` | `/api/shipments` | Shipment Service |
| `GET` | `/api/shipments/{trackingNumber}` | Shipment Service |
| `POST` | `/api/shipments/{trackingNumber}/customs-declarations` | Shipment Service |
| `GET` | `/api/shipments/{trackingNumber}/customs-declarations` | Shipment Service |

The gateway matches the path and forwards the request to the selected service. The route does not currently rewrite the request path.

The route is path-based and does not restrict HTTP methods at the gateway level. The backend service remains responsible for handling supported methods and endpoint behaviour.

Only the shipment route is currently configured. Customs declaration endpoints are not independently routed through the gateway at this stage.

## Configuration

The gateway uses Spring Cloud Config Client to retrieve its configuration.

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
- Actuator endpoint exposure and gateway access configuration.

The Eureka URL can be overridden through the `EUREKA_URL` environment variable.

In Docker Compose, the gateway connects to:

```text
http://config-server:8888
http://discovery-server:8761/eureka/
```

## Running Locally

The gateway depends on the Config Server and Eureka Discovery Server for its normal platform integration.

Start the infrastructure services from the repository root:

```bash
docker compose up -d discovery-server config-server
```

Then run the gateway:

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

The Config Server and Eureka Server must be reachable using the configured addresses.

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

The central gateway configuration exposes:

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Application health |
| `/actuator/info` | Application information |
| `/actuator/gateway` | Gateway route and operational information |

Gateway actuator access is configured as read-only.

Example:

```bash
curl http://localhost:8080/actuator/health
```

Inspect registered gateway routes:

```bash
curl http://localhost:8080/actuator/gateway/routes
```

These endpoints are currently exposed for development and operational inspection. Production deployment should apply an explicit management endpoint security and network access policy.

## Service Discovery and Load Balancing

The gateway uses the logical service identifier:

```text
lb://shipment-service
```

The `lb://` scheme instructs Spring Cloud Gateway to resolve the destination through Spring Cloud LoadBalancer.

Eureka provides the available service instances. This separates routing configuration from the physical location of backend instances.

The gateway therefore does not need a hardcoded shipment-service container address.

## Current Scope

Implemented:

- [x] Spring Cloud Gateway WebFlux application.
- [x] Eureka service discovery client.
- [x] Spring Cloud LoadBalancer integration.
- [x] Spring Cloud Config integration.
- [x] Shipment service route.
- [x] Actuator health and gateway endpoint exposure.
- [x] Docker Compose integration.

Not currently implemented:

- [ ] Authentication and authorisation at the gateway.
- [ ] Rate limiting and request throttling.
- [ ] Centralised API versioning.
- [ ] CORS policy management.
- [ ] Request correlation and distributed tracing.
- [ ] Circuit breaker and gateway-level retry policies.
- [ ] Additional backend service routes.
- [ ] Production-grade gateway security policies.

## Future Improvements

Potential enhancements include:

1. **Security:** Introduce OAuth2 resource server integration and JWT validation at the gateway.
2. **Traffic management:** Add rate limiting and request throttling.
3. **Resilience:** Introduce circuit breakers and carefully scoped retry policies.
4. **Observability:** Add distributed tracing and correlation IDs across service boundaries.
5. **API versioning:** Establish a consistent versioning strategy for external API consumers.
6. **Routing:** Expose additional services through explicit route definitions.

These are planned improvements, not existing gateway capabilities.

## Related Documentation

- [Logistics Platform](../README.md)
- [Discovery Server](../discovery-server/README.md)
- [Shipment Service](../shipment-service/README.md)
- [Custom Services](../custom-services/README.md)
