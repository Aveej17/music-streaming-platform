# UC-004 - Create Album API

## Overview

Allows an Administrator to create a new Album.

An Album acts as the aggregate root for Songs and represents a collection of songs contributed by one or more Artists.

Newly created Albums are always created in the **DRAFT** state and remain invisible to end users until explicitly published.

---

# Endpoint

POST /api/v1/admin/albums

---

# Authentication

Authorization: Bearer <ADMIN_JWT>

Required Role:

ROLE_ADMIN

---

# Request Body

```json
{
    "name": "Leo Original Motion Picture Soundtrack",
    "artistIds": [
        "8d8c2cf3-d4ea-4863-a07b-79d7b95df4af",
        "3c6839af-8a2f-4d73-a2fa-78b5a64a7128"
    ]
}
```

---

# Request Fields

| Field | Required | Description |
|--------|----------|-------------|
| name | Yes | Album name |
| artistIds | Yes | List of contributing Artist IDs |

---

# Success Response

HTTP Status

201 Created

Example

```json
{
    "albumId": "c7bb1b93-7dc4-47fd-b8e2-47f35dc61b7a",
    "name": "Leo Original Motion Picture Soundtrack",
    "artistIds": [
        "8d8c2cf3-d4ea-4863-a07b-79d7b95df4af",
        "3c6839af-8a2f-4d73-a2fa-78b5a64a7128"
    ],
    "status": "DRAFT"
}
```

---

# Business Rules

- Album name is mandatory.
- Album must reference one or more Artists.
- Every referenced Artist must already exist.
- Album is always created in **DRAFT** status.
- Album initially contains **zero Songs**.
- Album owns its Songs.
- Album cannot be published until at least one Song exists.

---

# Validation

| Scenario | Response |
|----------|----------|
| Missing name | 400 Bad Request |
| Blank name | 400 Bad Request |
| Missing artistIds | 400 Bad Request |
| Empty artistIds | 400 Bad Request |
| Invalid UUID | 400 Bad Request |

---

# Authorization

| User | Result |
|------|--------|
| Administrator | Allowed |
| Normal User | 403 Forbidden |
| Anonymous | 401 Unauthorized |

---

# Error Responses

## Artist Not Found

HTTP Status

404 Not Found

```json
{
    "errorCode": "ARTIST_NOT_FOUND",
    "message": "Artist not found."
}
```

---

## Invalid UUID

HTTP Status

400 Bad Request

```json
{
    "errorCode": "INVALID_UUID",
    "message": "artistIds contains an invalid UUID."
}
```

---

## Validation Failure

HTTP Status

400 Bad Request

```json
{
    "errorCode": "VALIDATION_FAILED",
    "message": "name: must not be blank"
}
```

---

# Database State After Creation

## albums

| Column | Value |
|--------|-------|
| album_id | Generated UUID |
| name | Request value |
| status | DRAFT |

---

## album_artists

One record is created for every Artist associated with the Album.

Example

| album_id | artist_id |
|-----------|-----------|
| Album UUID | Artist UUID |
| Album UUID | Artist UUID |

---

## album_songs

No records are created during Album creation.

The Album starts with an empty Song collection.

---

# Logging

Successful request produces logs similar to:

```
INFO  Album creation requested. name=Leo Original Motion Picture Soundtrack

DEBUG Persisting album. albumId=...

INFO  Album persisted successfully. albumId=...

INFO  Album created successfully. albumId=...
```

---

# Notes

Album creation is intentionally separated from Song creation.

This allows Administrators to:

- Create Albums in advance.
- Associate contributing Artists.
- Upload Songs later.
- Publish the Album only after the catalog is complete.

This design models the real-world music publishing workflow and keeps the Album lifecycle explicit.