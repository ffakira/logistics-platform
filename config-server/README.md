# Config Server

Centralised configuration service for the Logistics Platform, built with Spring Boot and Spring Cloud Config Server.

The Config Server provides application-specific configuration to distributed services through a central HTTP endpoint. It currently uses Spring Cloud Config's native filesystem backend to read configuration files from the `config-repo` directory.

## Responsibilities

The Config Server is responsible for:

- Serving externalised configuration to Spring Boot applications.
- Resolving configuration by application name and profile.
- Providing a central configuration endpoint for platform services.
- Supporting environment-specific configuration through Spring property resolution.
- Keeping application configuration separate from individual service codebases.

It does not own business data or participate in shipment and customs workflows.

## Technology Stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2.0 |
| Configuration management | Spring Cloud Config 2026.0.0 |
| Configuration backend | Native filesystem |
| Monitoring | Spring Boot Actuator |
| Build | Maven |
| Containerisation | Docker |

## Project Structure

```text
config-server/
├── src/
│   └── main/
│       ├── java/
│       │   └── dev/akiraff/configserver/
│       │       └── ConfigServerApplication.java
│       └── resources/
│           └── application.properties
├── pom.xml
└── mvnw
```

## Configuration

The application is configured through `src/main/resources/application.properties`:

```properties
spring.application.name=config-server

server.port=8888

spring.profiles.active=native

spring.cloud.config.server.native.search-locations=file:../config-repo
```

### Native Backend

The `native` profile configures Spring Cloud Config to read configuration from the local filesystem.

```properties
spring.cloud.config.server.native.search-locations=file:../config-repo
```

The configuration directory contains the property files for the platform applications:

```text
config-repo/
├── api-gateway.properties
├── import-management-service.properties
└── siscomex-integration-service.properties
```

The Config Server resolves these files according to the requesting application's name and active profile.

## Configuration API

The Config Server exposes configuration through Spring Cloud Config's HTTP API.

Endpoint format:

```http
GET /{application}/{profile}
```

Available application configuration:

| Application | Endpoint |
|---|---|
| API Gateway | `GET /api-gateway/default` |
| Shipment Service | `GET /import-management-service/default` |
| Custom Services | `GET /siscomex-integration-service/default` |

Local examples:

```bash
curl http://localhost:8888/api-gateway/default
```

```bash
curl http://localhost:8888/import-management-service/default
```

```bash
curl http://localhost:8888/siscomex-integration-service/default
```

Successful responses contain the resolved configuration property sources and associated metadata.

## Client Integration

Applications consume centralised configuration through Spring Boot configuration imports.

Example:

```properties
spring.config.import=optional:configserver:http://localhost:8888
```

In Docker Compose, the Config Server hostname is used instead:

```text
optional:configserver:http://config-server:8888
```

The platform currently configures the API Gateway, Shipment Service, and Custom Services as Config Server clients.

The `optional:` prefix allows an application to continue startup when the Config Server is unavailable. This is a deliberate availability trade-off: it also means a client may start without receiving centrally managed configuration.

## Docker Compose

The Config Server is built using the repository's shared Dockerfile.

Its Compose configuration:

```yaml
config-server:
  build:
    context: .
    dockerfile: Dockerfile
    args:
      SERVICE: config-server
  container_name: config-server
  ports:
    - "8888:8888"
  environment:
    SPRING_PROFILES_ACTIVE: native
    SPRING_CLOUD_CONFIG_SERVER_NATIVE_SEARCH_LOCATIONS: file:/config-repo
  volumes:
    - ./config-repo:/config-repo:ro
```

The host configuration directory is mounted into the container as read-only.

This allows configuration files to remain in the repository while the Config Server reads them from the container filesystem.

### Start the service

Run from the platform repository root:

```bash
docker compose up -d --build config-server
```

Inspect its status:

```bash
docker compose ps config-server
```

Inspect logs:

```bash
docker compose logs -f config-server
```

Check application health:

```bash
curl http://localhost:8888/actuator/health
```

## Operational Considerations

### Configuration availability

The Config Server is a shared infrastructure dependency for applications that import remote configuration.

The current Compose setup uses health checks and service dependencies to wait for Config Server health before starting its clients.

However, client imports are optional. Startup ordering does not guarantee that a client has successfully loaded every remote property.

### Configuration changes

The native backend reads configuration from the mounted filesystem. Changes to property files can be made in `config-repo`.

The current implementation does not configure a distributed refresh mechanism or automatic propagation of changed properties to running clients. Do not assume that changing a file automatically refreshes application configuration.

### Security

The current Config Server does not define authentication or authorisation for its configuration endpoints.

Configuration containing credentials or secrets must not be committed to the repository. Supply sensitive values through environment variables or an appropriate secrets-management solution.

## Current Scope

Implemented:

- [x] Spring Cloud Config Server.
- [x] Native filesystem configuration backend.
- [x] Application-specific configuration resolution.
- [x] HTTP configuration endpoints.
- [x] Docker Compose integration.
- [x] Read-only configuration directory mount.
- [x] Actuator health endpoint.

Potential future improvements:

- [ ] Git-backed configuration repository.
- [ ] Authentication and authorisation for configuration endpoints.
- [ ] Encrypted configuration properties.
- [ ] Environment-specific profiles for development, staging, and production.
- [ ] Configuration refresh and propagation.
- [ ] Configuration versioning and change auditing.
- [ ] High availability and operational resilience.

These items are future improvements, not existing capabilities.

## Related Documentation

- [Configuration Repository](../config-repo/README.md)
- [API Gateway](../api-gateway/README.md)
- [Shipment Service](../import-management-service/README.md)
- [Custom Services](../siscomex-integration-service/README.md)
- [Discovery Server](../discovery-server/README.md)
- [Project Overview](../README.md)
