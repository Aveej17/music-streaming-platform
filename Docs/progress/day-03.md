# Progress - 2026-07-31 (Day-03)

## Objective

Shifted focus from the Identity module to the core business domain of the Music Streaming Platform.

Established the foundation for the **Catalog Service**, which will manage Artists, Albums, and Songs.

---

# Identity Module Wrap-up

## Authorization

- Introduced Role based authorization.
- Added `Role` enum.
    - `ROLE_USER`
    - `ROLE_ADMIN`

- Updated User domain model to support roles.
- Persisted user roles in PostgreSQL.
- Added role to JWT generation.

---

## Bootstrap Administrator

Implemented application startup bootstrap.

### Features

- Automatically creates a default administrator account on application startup.
- Prevents duplicate administrator creation.
- Password stored as BCrypt hash.
- Added startup logging.

### Learning

- Learned Spring Boot `ApplicationRunner`.
- Understood application startup lifecycle.
- Used bootstrap mechanism instead of exposing an Admin Registration API.

---

## Logging

Enhanced startup logging.

Bootstrap events are now persisted inside:

- `application.log`

Logged events include:

- Checking bootstrap administrator
- Administrator already exists
- Administrator creation
- Successful bootstrap completion

---

# Catalog Module

Started implementation of the Catalog bounded context.

---

## Domain Design

Finalized the core catalog entities.

### Artist

- UUID identifier
- Name
- Multiple roles

### Album

- UUID identifier
- Album name
- Collection of Song IDs

### Song

- Designed to belong to exactly one Album.
- Can reference multiple Artists.

---

## Artist Roles

Finalized Artist roles as a Domain Enum.

```java
ACTOR
SINGER
LYRICIST
MUSIC_DIRECTOR
```

### Design Decision

Rejected introducing a dedicated `ArtistRole` table.

Reason:

- Roles are fixed business concepts.
- They are not user-managed data.
- Enum + `@ElementCollection` keeps the model simple and expressive.

---

# Persistence Layer

Implemented persistence foundation for Artist.

Created:

- `ArtistEntity`
- `ArtistPersistenceMapper`
- `JpaArtistRepository`
- `ArtistRepository`
- `ArtistRepositoryImpl`

### Mapping

Implemented:

- Domain → Entity
- Entity → Domain

Following the same architecture established in the Identity module.

---

# Service Layer

Introduced:

```
ArtistService
```

Decision:

Avoided creating a dedicated `CreateArtistService`.

Reason:

- Future operations like:
    - create
    - update
    - get
- naturally belong inside a single ArtistService.

Can be split later if the service grows significantly.

---

# REST API

Designed Admin endpoint.

```
POST /api/v1/admin/artists
```

Responsibilities:

- Accept artist creation request.
- Validate input.
- Delegate business logic.
- Return created Artist.

---

# Security

Established authorization strategy.

```
/api/v1/auth/**
```

→ Public

```
/api/v1/admin/**
```

→ ROLE_ADMIN

Decision:

Use URL namespace instead of securing every endpoint individually.

This allows future Admin APIs to inherit authorization automatically.

Examples:

- Create Artist
- Create Album
- Create Song

---

# Architectural Decisions

## Kept Identity Stable

Made a conscious decision to stop enhancing Identity V1.

Future improvements intentionally postponed:

- Refresh Tokens
- OAuth
- Password Reset
- Account Locking
- Admin Management
- Advanced RBAC

Reason:

Identity enables the product.

It is not the product.

---

## Product-first Development

Shifted implementation strategy.

Instead of building generic CRUD endpoints,

focus is now on implementing real business use cases.

Current use case:

```
Admin creates an Artist
```

Upcoming:

- Create Album
- Add Song to Album
- Browse Catalog
- Playlist Management

---

# Lessons Learned

- Domain modeling should be driven by business requirements.
- Not every relationship requires a dedicated entity.
- Fixed business concepts are often better represented as Enums.
- Clean Architecture pattern established in Identity can be reused across new modules.
- Authentication should stop evolving once it sufficiently supports the business.

---

# Current Status

## Identity

✅ Registration

✅ Login

✅ JWT

✅ Role based authorization

✅ Bootstrap administrator

✅ Logging

---

## Catalog

✅ Domain model

✅ Artist persistence

✅ Repository layer

✅ Service layer

🔄 Artist Controller & API testing (in progress)

---

# Next Steps

- Complete Artist Controller.
- Test Artist creation using Admin JWT.
- Persist Artist successfully.
- Begin Album creation use case.