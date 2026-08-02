# UC-005 - Add Song to Album API

## Overview

Allows an Administrator to add a song to an existing album.

A song cannot exist independently in the system. Every song belongs to exactly one album.

This endpoint is protected and requires an Administrator JWT.

---

## Endpoint

POST /api/v1/admin/albums/{albumId}/songs

---

## Authentication

Authorization: Bearer <ADMIN_JWT>

Required Role:

ROLE_ADMIN

---

## Path Parameters

| Name | Type | Description |
|------|------|-------------|
| albumId | UUID | Album to which the song will be added |

---

## Request Body

```json
{
    "title": "Naa Ready",
    "durationInSeconds": 245,
    "audioUrl": "https://demo-storage.local/leo/naa-ready.mp3",
    "artistIds": [
        "8d8c2cf3-d4ea-4863-a07b-79d7b95df4af"
    ]
}
```

---

## Request Fields

| Field | Required | Description |
|--------|----------|-------------|
| title | Yes | Song title |
| durationInSeconds | Yes | Song duration in seconds |
| audioUrl | Yes | Temporary audio URL used for V1 development |
| artistIds | Yes | List of contributing artists |

---

## Success Response

HTTP Status

201 Created

Example

```json
{
    "songId": "afcceab8-8f2b-4c72-a53e-b8f94e9b3b0b",
    "title": "Naa Ready",
    "durationInSeconds": 245,
    "audioUrl": "https://demo-storage.local/leo/naa-ready.mp3",
    "albumId": "6a6d6cf5-6dc7-4b59-b63e-cfa9f391d11f",
    "artistIds": [
        "8d8c2cf3-d4ea-4863-a07b-79d7b95df4af"
    ]
}
```

---

## Business Rules

- Album must exist.
- Song always belongs to exactly one Album.
- Song cannot exist without an Album.
- One or more Artists must be associated with the Song.
- Every Artist must already exist.
- Song is automatically associated with the Album.
- Album maintains ownership of all its Songs.
- Song creation and Album update execute within a single transaction.

---

## Validation

| Scenario | Response |
|----------|----------|
| Missing title | 400 Bad Request |
| Blank title | 400 Bad Request |
| Missing duration | 400 Bad Request |
| Missing audioUrl | 400 Bad Request |
| Empty artistIds | 400 Bad Request |
| Invalid UUID | 400 Bad Request |

---

## Authorization

| User | Result |
|------|--------|
| Administrator | Allowed |
| Normal User | 403 Forbidden |
| Anonymous | 401 Unauthorized |

---

## Error Responses

### Album Not Found

404 Not Found

```json
{
    "errorCode": "ALBUM_NOT_FOUND",
    "message": "Album not found."
}
```

---

### Artist Not Found

404 Not Found

```json
{
    "errorCode": "ARTIST_NOT_FOUND",
    "message": "Artist not found."
}
```

---

### Invalid UUID

400 Bad Request

```json
{
    "errorCode": "INVALID_UUID",
    "message": "artistIds contains an invalid UUID."
}
```

---

## Technical Notes

Current implementation stores a **temporary/demo audio URL** inside the database.

Example:

```
https://demo-storage.local/leo/naa-ready.mp3
```

This is intentionally done to complete the Catalog workflow without introducing file storage infrastructure.

### Planned V1 Enhancement

The demo URL will be replaced with a real file upload solution.

Planned architecture:

Administrator
│
▼
Upload MP3
│
▼
Object Storage
(S3 / MinIO)
│
▼
audioUrl returned
│
▼
Persist Song Metadata

Only the generated `audioUrl` will be stored in PostgreSQL.

The actual audio file will never be stored inside the relational database.

This enhancement is planned as part of Version 1.