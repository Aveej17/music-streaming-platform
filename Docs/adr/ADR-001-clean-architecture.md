# Music Streaming Platform

## Architecture

The backend follows a feature-based Clean Architecture with DDD-inspired domain modeling.

```
Client
    │
    ▼
Controller
    │
    ▼
Application Service
    │
    ▼
Domain Model
    │
    ▼
Repository Port
    │
    ▼
Persistence Adapter
    │
    ▼
JPA Repository
    │
    ▼
PostgreSQL
```

## Layers

### Controller

Responsibilities

- HTTP
- Validation
- Response mapping

No business logic.

---

### Application

Responsibilities

- Use case orchestration
- Transaction boundaries
- Logging

---

### Domain

Responsibilities

- Business rules
- Entities
- Value Objects

Framework independent.

---

### Infrastructure

Responsibilities

- Persistence
- Security
- External integrations