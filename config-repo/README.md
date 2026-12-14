# Configuration Repository

Centralised external configuration for the Logistics Platform's Spring Boot services, served through [Spring Cloud Config](https://docs.spring.io/spring-cloud-config/reference/).

This directory contains application-specific `.properties` files consumed by the Config Server. It keeps service configuration outside individual application packages and provides a shared configuration source for local and containerised environments.

## Repository Structure

```text
config-repo/
├── api-gateway.properties
├── import-management-service.properties
└── siscomex-integration-service.properties
```

Spring Cloud Config resolves configuration files using the application name and active profile.

The current repository uses the default profile and does not define profile-specific configuration files.

## Configuration Files

| File | Application | Responsibility |
|---|---|---|
| `api-gateway.properties` | `api-gateway` | Gateway routing, service discovery, and Actuator exposure |
| `import-management-service.properties` | `import-management-service` | Database connectivity, JPA, Flyway, and service discovery |
| `siscomex-integration-service.properties` | `siscomex-integration-service` | Database connectivity, Kafka, customs events, Siscomex, and service discovery |

### API Gateway

`api-gateway.properties` defines:

- HTTP port `8080`.
- Eureka service registry location.
- Shipment service route using `lb://import-management-service`.
- Gateway Actuator endpoint access and exposure.

The current route matches:

```text
/api/shipments/**
```

### Shipment Service

`import-management-service.properties` defines:

- HTTP port `8081`.
- Eureka service registry location.
- PostgreSQL connection settings.
- Hibernate schema validation.
- Flyway migration configuration.
- JPA Open Session in View disabled.
- Actuator endpoint exposure.

Hibernate uses `ddl-auto=validate`, leaving schema changes to Flyway migrations rather than automatic Hibernate schema generation.

### Custom Services

`siscomex-integration-service.properties` defines:

- HTTP port `8082`.
- Eureka service registry location.
- Kafka bootstrap servers and consumer group.
- Kafka producer serializers.
- Customs declaration event topic and outbox polling interval.
- PostgreSQL connection settings.
- Hibernate schema validation and the `customs` default schema.
- Flyway schema configuration.
- Siscomex API and webhook settings.
- Actuator endpoint exposure.

The configured customs event topic is:

```text
customs.declaration.status-changed
```

## Configuration Server

The `config-server` application runs Spring Cloud Config Server on port `8888`.

It uses the native profile:

```properties
spring.profiles.active=native
spring.cloud.config.server.native.search-locations=file:../config-repo
```

The native backend reads configuration from the filesystem rather than a Git repository.

### Docker Compose

In the Compose environment, the repository is mounted into the Config Server container:

```yaml
volumes:
  - ./config-repo:/config-repo:ro
```

The container is configured to use:

```text
file:/config-repo
```

The read-only mount prevents the Config Server from modifying the host configuration files.

## Configuration Resolution

Spring Cloud Config exposes application configuration through endpoints following this pattern:

```http
GET /{application}/{profile}
```

Examples:

```http
GET http://localhost:8888/api-gateway/default
GET http://localhost:8888/import-management-service/default
GET http://localhost:8888/siscomex-integration-service/default
```

The application name corresponds to the configuration filename without the `.properties` extension.

For example:

```text
spring.application.name=import-management-service
```

resolves:

```text
import-management-service.properties
```

## Environment Variables

Configuration values that vary between environments use Spring property placeholders with defaults.

For example:

```properties
spring.datasource.url=${DATABASE_URL:jdbc:postgresql://localhost:5432/logistics}
```

This allows the same configuration file to work in local development and Docker Compose without maintaining separate copies.

Current environment-variable overrides include:

| Variable | Used by | Purpose |
|---|---|---|
| `EUREKA_URL` | Gateway, Shipment, Custom Services | Eureka registry URL |
| `DATABASE_URL` | Shipment, Custom Services | JDBC connection URL |
| `DATABASE_USERNAME` | Shipment, Custom Services | Database username |
| `DATABASE_PASSWORD` | Shipment, Custom Services | Database password |
| `KAFKA_BOOTSTRAP_SERVERS` | Custom Services | Kafka bootstrap servers |
| `SISCOMEX_BASE_URL` | Custom Services | Siscomex API base URL |
| `SISCOMEX_CLIENT_ID` | Custom Services | Siscomex client identifier |
| `SISCOMEX_CLIENT_SECRET` | Custom Services | Siscomex client secret |
| `SISCOMEX_WEBHOOK_SECRET` | Custom Services | Webhook secret |

Credentials and secrets should be supplied through the runtime environment, not committed to this repository.

The Compose environment obtains custom service environment variables from `siscomex-integration-service/.env`.

## Adding Configuration for a Service

To introduce centralised configuration for another application:

1. Create a property file named after its Spring application name.
2. Add the configuration properties required by that application.
3. Configure the application to import configuration from the Config Server.
4. Ensure the Config Server can access the repository directory.
5. Verify the resolved configuration through the Config Server endpoint.

For example, an application named `billing-service` would use:

```text
config-repo/billing-service.properties
```

## Development Guidelines

- Keep application-specific configuration in its corresponding property file.
- Use environment-variable placeholders for environment-dependent values.
- Never commit credentials, tokens, or other secrets.
- Avoid duplicating configuration across services unless ownership or behaviour requires it.
- Keep database schema ownership and migration configuration explicit.
- Treat configuration changes as application behaviour changes and review them accordingly.
- Do not assume that a property is supported merely because it can be declared; verify that the consuming application actually uses it.

## Current Scope

Implemented:

- [x] Spring Cloud Config Server integration.
- [x] Native filesystem configuration backend.
- [x] Centralised configuration for API Gateway.
- [x] Centralised configuration for Shipment Service.
- [x] Centralised configuration for Custom Services.
- [x] Environment-variable overrides for environment-dependent settings.
- [x] Read-only configuration mount in Docker Compose.

Not currently documented as implemented:

- [ ] Git-backed configuration repository.
- [ ] Encrypted configuration properties.
- [ ] Configuration refresh and distributed refresh propagation.
- [ ] Separate development, staging, and production profiles.
- [ ] Configuration change auditing and versioning.

These are potential future improvements, not current capabilities.

## Related Documentation

- [Config Server](../config-server/README.md)
- [API Gateway](../api-gateway/README.md)
- [Shipment Service](../import-management-service/README.md)
- [Custom Services](../siscomex-integration-service/README.md)
- [Project Overview](../README.md)
