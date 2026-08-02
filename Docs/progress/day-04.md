# Progress - 2026-08-01 (Day-04)

## Goal

Continue building the Catalog Service by implementing Album and Song management use cases.

---

# Completed Today

## UC-004 Create Album

Implemented complete Create Album workflow.

Completed:

- Album Domain Model
- AlbumStatus (DRAFT)
- Album Persistence Entity
- Album Mapper
- Album Repository
- Album Service
- Album Controller
- Album Creation API
- Album Validation
- Artist existence validation
- Exception handling
- Logging

Business Rules implemented:

- Album starts as DRAFT.
- Album must reference one or more existing Artists.
- Album initially contains zero Songs.
- Album owns its Songs.

---

## UC-005 Add Song to Album

Implemented complete Add Song workflow.

Completed:

- Song Domain Model
- Song Persistence Entity
- Song Mapper
- Song Repository
- Song Service
- Song Controller
- Add Song API
- Album ownership update
- Transactional behavior
- Validation
- Exception handling
- Logging

Business Rules implemented:

- Song belongs to exactly one Album.
- Song cannot exist without an Album.
- Song references one or more Artists.
- Every Artist must exist.
- Album ownership is maintained through Album.songIds.
- Song creation and Album update execute inside a single transaction.

---

# Exception Handling Improvements

Added support for:

- Artist Not Found
- Album Not Found
- Invalid UUID
- Request Validation
- Global Exception Handling

Improved API error consistency across the application.

---

# Authentication

Verified:

- JWT Authentication
- Role Based Authorization
- Administrator-only Catalog APIs

---

# Testing

Successfully tested:

- Create Album
- Add Song
- Invalid Album
- Invalid Artist
- Invalid UUID
- Validation failures
- Unauthorized requests
- Forbidden requests

---

# Design Decisions

## Song Ownership

A Song always belongs to exactly one Album.

Song cannot exist independently.

Album acts as the aggregate root for Song ownership.

---

## Temporary Audio URL

For development purposes, Song currently stores a **demo audio URL**.

Example:

```
https://demo-storage.local/leo/naa-ready.mp3
```

This is an intentional design decision to avoid coupling the Catalog module with file storage infrastructure too early.

---

## Planned V1 Enhancement

The current demo URL will be replaced with a real upload pipeline.

Planned implementation:

- Upload audio using Multipart API
- Store files in Object Storage (S3 / MinIO)
- Persist only the generated audio URL
- Never store audio binaries inside PostgreSQL

This enhancement remains **within the scope of Version 1**.

---

# Current Use Case Status

Identity

- ✅ Register
- ✅ Login
- ✅ JWT Authentication
- ✅ Role Based Authorization

Catalog

- ✅ Create Artist
- ✅ Create Album
- ✅ Add Song to Album

Remaining

- Publish Album
- Browse Artists
- Browse Albums
- Browse Songs
- Stream Song
- Playlist Management

---

# Learning Highlights

Today's implementation introduced the first transactional business workflow involving multiple aggregates.

Key concepts practiced:

- Aggregate ownership
- Transaction management
- Cross-aggregate validation
- Rich domain behavior
- Exception handling
- Repository coordination
- REST API design
- Production-style layering

---

## Overall Progress

The Catalog module now supports creating a complete music hierarchy:

Artist
↓
Album (Draft)
↓
Song

The foundation for publishing albums and streaming music is now established.