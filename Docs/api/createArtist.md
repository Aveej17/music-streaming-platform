# Create Artist API

## Overview

Creates a new Artist in the Music Catalog.

This endpoint is intended for **Music Streaming Platform Administrators** to onboard artists who can later be associated with Albums and Songs.

---

## Endpoint

```http
POST /api/v1/admin/artists
```

---

## Authorization

| Requirement | Value |
|------------|-------|
| Authentication | Required |
| Authorization | ROLE_ADMIN |
| JWT | Required |

---

## Request Headers

```http
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

---

## Request Body

```json
{
  "name": "A.R. Rahman",
  "roles": [
    "MUSIC_DIRECTOR",
    "SINGER"
  ]
}
```

---

## Request Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| name | String | Yes | Display name of the artist |
| roles | Set<ArtistRole> | Yes | One or more artist roles |

---

## Supported Artist Roles

```text
ACTOR

SINGER

LYRICIST

MUSIC_DIRECTOR
```

---

## Success Response

### HTTP Status

```http
201 Created
```

### Response Body

```json
{
  "artistId": "ef36c0cf-c4b7-442f-9e33-9580af3d1b92",
  "name": "A.R. Rahman",
  "roles": [
    "MUSIC_DIRECTOR",
    "SINGER"
  ]
}
```

---

## Validation Rules

| Rule | Description |
|------|-------------|
| Artist name | Mandatory |
| Roles | At least one role must be provided |

---

## Error Responses

### Invalid Request

**HTTP 400**

```json
{
    "timestamp": "2026-08-01T10:25:41Z",
    "status": 400,
    "error": "VALIDATION_FAILED",
    "message": "Artist name must not be blank",
    "path": "/api/v1/admin/artists"
}
```

---

### Unauthorized

**HTTP 401**

```json
{
    "timestamp": "2026-08-01T10:28:11Z",
    "status": 401,
    "error": "UNAUTHORIZED",
    "message": "Authentication required",
    "path": "/api/v1/admin/artists"
}
```

---

### Forbidden

**HTTP 403**

Returned when an authenticated user without `ROLE_ADMIN` attempts to create an artist.

```json
{
    "timestamp": "2026-08-01T10:29:15Z",
    "status": 403,
    "error": "FORBIDDEN",
    "message": "Access denied",
    "path": "/api/v1/admin/artists"
}
```

---

## Business Rules

- Only administrators can create artists.
- Artist name is required.
- At least one Artist Role must be assigned.
- Artist names are **not required to be unique**.
- Multiple roles can be associated with the same artist.

---

## Example cURL

```bash
curl --location --request POST '/api/v1/admin/artists' \
--header 'Authorization: Bearer <JWT_TOKEN>' \
--header 'Content-Type: application/json' \
--data '{
    "name": "A.R. Rahman",
    "roles": [
        "MUSIC_DIRECTOR",
        "SINGER"
    ]
}'
```

---

## Logging

The following events are logged during request processing:

- Artist creation request received.
- Artist persistence initiated.
- Artist persisted successfully.
- Artist creation completed.

Application logs are written to:

```
logs/application.log
```

---

## Notes

- This API is part of the **Catalog Service**.
- This endpoint represents the first administrative operation in the Catalog module.
- Created artists can later be associated with Albums and Songs.
- Duplicate artist names are permitted to reflect real-world scenarios.