# ADR-003

## Title

Use Neon PostgreSQL instead of local PostgreSQL.

## Status

Accepted

## Context

Running PostgreSQL locally increases setup effort and reduces portability.

## Decision

Use Neon managed PostgreSQL for development.

## Consequences

Pros

- No local installation
- Accessible anywhere
- Real PostgreSQL

Cons

- Internet dependency
- Credentials managed securely