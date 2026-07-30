# ADR-002: Identity & Authentication Design

**Status:** Accepted

**Date:** 30 July 2026

---

## Context

The Music Streaming Platform requires authentication before implementing any business functionality such as playlists, favorites, or listening history.

The goal was to build a secure and maintainable authentication module that can support future features without significant redesign.

---

## Decision

### Registration

- Passwords are hashed using BCrypt.
- Email uniqueness is enforced.
- Domain value objects validate business invariants.

---

### Login

Authentication follows this flow:

```
Request
    ↓
Validate Request
    ↓
Find User
    ↓
Verify Password
    ↓
Generate JWT
    ↓
Return Access Token
```

The application never reveals whether the email or password is incorrect.

Both scenarios return:

```
Invalid email or password.
```

---

### JWT

JWT generation is isolated behind a dedicated `JwtService`.

Responsibilities:

- Generate access tokens
- Extract token subject
- Validate tokens

Current token contains:

- Subject (User ID)
- Email
- Issued Time
- Expiration Time

Refresh tokens are intentionally postponed until later project stages.

---

### Validation Strategy

Validation is split into two layers.

#### API Layer

Responsible for validating request format.

Examples:

- `@Email`
- `@NotBlank`

Purpose:

Reject malformed HTTP requests.

---

#### Domain Layer

Responsible for protecting business rules.

Implemented through Value Objects such as:

- `Email`
- `Password`

This guarantees domain integrity regardless of where the input originates.

---

### Exception Handling

Business exceptions remain inside their respective modules.

Examples:

- `InvalidCredentialsException`
- `EmailAlreadyExistsException`

API response formatting is centralized inside the shared exception package.

Benefits:

- Consistent error responses
- Reusable infrastructure
- Easier maintenance

---

### Logging Strategy

Application logging and HTTP access logging are treated separately.

Business logs capture application events.

Access logs capture:

- HTTP Method
- URI
- Status Code
- Request Duration

This separation improves observability without polluting business logs.

---

## Consequences

### Advantages

- Authentication logic is isolated from business modules.
- JWT implementation can evolve independently.
- Validation responsibilities are clearly separated.
- Consistent error responses across the application.
- Secure authentication flow.

### Trade-offs

- Slightly more classes compared to a minimal implementation.
- Additional abstraction through service interfaces.

These trade-offs improve maintainability and align with Clean Architecture principles.

---

## Future Considerations

The following features are intentionally postponed:

- Refresh Tokens
- OAuth2 Login
- Email Verification
- Password Reset
- Multi-Factor Authentication
- Token Revocation
- Redis-backed Session Management

These can be introduced without major changes to the current design.