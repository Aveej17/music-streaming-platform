# ADR-004

## Title

Use Flyway for schema migrations.

## Status

Accepted

## Context

Schema changes must be version controlled.

## Decision

Flyway will manage all database migrations.

Development

- Hibernate temporarily uses ddl-auto=update.

Production

- Flyway enabled.
- Hibernate uses ddl-auto=validate.

## Consequences

Pros

- Repeatable deployments
- Versioned schema
- Roll-forward migration strategy