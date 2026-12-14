# Discovery Server

The Discovery Server provides service registration and discovery for the Logistics Platform using Netflix Eureka.

It acts as the central service registry, allowing independently deployed Spring Boot applications to register themselves and discover other services without relying on hardcoded network locations.

## Responsibilities

- Provide a central service registry.
- Accept service registration from application instances.
- Maintain registered service-instance information.
- Allow services to discover other registered services.
- Support service-to-service communication through logical service identifiers.
- Provide a foundation for dynamic routing through the API Gateway.

## Architecture

```text
                  Discovery Server
                   Netflix Eureka
                    localhost:8761
                          |
              +-----------+-----------+
              |           |           |
              v           v           v
         API Gateway  Shipment     Custom Services
                      Service
```

Applications register with Eureka using their configured service identity and network location.

The API Gateway uses service discovery to resolve registered service instances when routing requests.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Application runtime |
| Spring Boot 4.2.0 | Application framework |
| Spring Cloud 2026.0.0 | Cloud integration |
| Netflix Eureka Server | Service registry |
| Spring Boot Actuator | Application health endpoints |
| Maven | Build and dependency management |
| Docker | Containerisation |
| Docker Compose | Local infrastructure orchestration |

## Configuration

The application configuration is located at:

`src/main/resources/application.properties`

```properties
spring.application.name=discovery-server

server.port=8761

eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

### Configuration explanation

| Property | Description |
|---|---|
| `spring.application.name` | Application identity |
| `server.port` | HTTP port exposed by the registry |
| `eureka.client.register-with-eureka=false` | Prevents the registry from registering itself as a client |
| `eureka.client.fetch-registry=false` | Prevents the registry from fetching another registry's service list |

The server operates as the registry rather than as an ordinary Eureka client.

Client applications configure the registry URL through their own application configuration or environment variables.

## Eureka Dashboard

Once the service is running, the Eureka dashboard is available at:

[http://localhost:8761](http://localhost:8761)

The dashboard provides visibility into registered application instances, their status and available instance information.

The registry also exposes its health endpoint through Spring Boot Actuator:

```text
GET http://localhost:8761/actuator/health
```

Example:

```bash
curl -i http://localhost:8761/actuator/health
```

## Running Locally

### Using Docker Compose

From the repository root:

```bash
docker compose -f compose.yml up -d --build discovery-server
```

Check the container:

```bash
docker compose -f compose.yml ps discovery-server
```

Inspect application logs:

```bash
docker compose -f compose.yml logs -f discovery-server
```

The service is exposed on:

```text
http://localhost:8761
```

### Running with Maven

From the repository root:

```bash
cd discovery-server
./mvnw spring-boot:run
```

Build the application:

```bash
./mvnw clean package
```

Build without running tests:

```bash
./mvnw clean package -DskipTests
```

## Integration with Other Services

Client applications must configure Eureka to use the Discovery Server.

Example:

```properties
eureka.client.service-url.defaultZone=${EUREKA_URL:http://localhost:8761/eureka/}
```

In Docker Compose, the internal registry address is:

```text
http://discovery-server:8761/eureka/
```

### Service registration

When a client application starts, it registers its application instance with Eureka.

The registration contains information used by other services to locate the instance, including its service identity and network address.

### Service discovery

Applications can resolve registered services through their logical service identifiers rather than maintaining static host and port configurations.

For example, the API Gateway can route shipment requests to the registered `import-management-service` application.

This allows service instances to change their network locations without requiring consumers to maintain hardcoded addresses.

## Docker Compose Integration

The root `compose.yml` defines the Discovery Server container.

```yaml
discovery-server:
  build:
    context: .
    dockerfile: Dockerfile
    args:
      SERVICE: discovery-server
  container_name: discovery-server
  ports:
    - "8761:8761"
  healthcheck:
    test:
      - CMD-SHELL
      - curl -fsS http://localhost:8761/actuator/health || exit 1
    interval: 10s
    timeout: 5s
    retries: 15
    start_period: 30s
```

Dependent services use the Compose service name to communicate with the registry.

The API Gateway and other services should start after the Discovery Server is healthy.

## Development Guidelines

- Keep the Discovery Server focused on service registration and discovery.
- Do not place business logic in the registry.
- Do not use hardcoded container IP addresses for service discovery.
- Configure client applications through environment variables or centralised configuration.
- Keep registry configuration separate from individual service configuration.
- Ensure dependent services wait for registry availability during local startup.
- Monitor registry health and application registration status.
- Avoid exposing the registry publicly without appropriate network and security controls.

## Operational Considerations

The current implementation is intended for local development and integration testing.

Before production deployment, evaluate:

- Authentication and access restrictions for the Eureka dashboard and registry endpoints.
- TLS for registry communication.
- Network isolation and firewall rules.
- High availability and registry failure behaviour.
- Instance lease renewal and expiration settings.
- Health-check and readiness policies.
- Monitoring and alerting.
- Deployment topology and network configuration.

A single Discovery Server instance is a single point of failure. Production availability requirements should determine whether a replicated Eureka deployment is necessary.

## Project Status

The Discovery Server is implemented and integrated into the local Docker Compose environment.

Current capabilities:

- [x] Spring Boot application.
- [x] Netflix Eureka Server configuration.
- [x] Dedicated application port (`8761`).
- [x] Standalone registry configuration.
- [x] Docker image build integration.
- [x] Docker Compose service definition.
- [x] Actuator health endpoint.
- [x] Integration with the platform's service-discovery infrastructure.

Further production hardening and high-availability configuration remain future work.

## Related Documentation

- [Logistics Platform](../README.md)
- [Integration Roadmap](../docs/roadmap/integrations.md)
- [Netflix Eureka](https://github.com/Netflix/eureka)
- [Spring Cloud Netflix](https://docs.spring.io/spring-cloud-netflix/reference/)
