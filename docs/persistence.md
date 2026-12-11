# Persistence Architecture

## Repository Pattern

The application layer defines repository interfaces (ports). Infrastructure implements those interfaces using Spring Data JPA and PostgreSQL.

The application depends on abstractions rather than database-specific implementations.

## Domain Model vs Persistence Model

Domain objects represent business concepts and enforce business rules.

JPA entities represent the database structure and persistence lifecycle.

They are deliberately separate. A mapper translates between the two representations.

## Transaction Boundaries

Shipment acceptance must persist the shipment, its sender and recipient addresses, and its initial tracking event in a single database transaction.

If any operation fails, the transaction must roll back.

## Optimistic Locking

The `shipments.version` column will support optimistic locking through JPA's `@Version` annotation. This helps prevent concurrent updates from silently overwriting one another.

## Technology

- Spring Data JPA
- Hibernate
- PostgreSQL
- Flyway
- Spring transaction management