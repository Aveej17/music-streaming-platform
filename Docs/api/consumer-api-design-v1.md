# Music Streaming Platform - Consumer API Design (V1)

## API Contract Design

### Objective

Design the public APIs that allow users to discover and consume the music catalog.

**No implementation details are covered in this document.**

The purpose of this document is to freeze the API contracts before writing code.

---

# Design Principles

- Consumer APIs expose **only published content**.
- APIs are designed around **user journeys**, not database tables.
- Song is the only playable entity.
- Artist and Album are navigation entities that help users discover Songs.
- Every endpoint should return exactly the data required by its screen.
- Pagination is supported for all browse APIs.

---

# Consumer Navigation Flow

```text
Home
 │
 ▼
Search
 │
 ├─────────────► Artist
 │                 │
 │                 ▼
 │             Artist Details
 │                 │
 │                 ▼
 │               Albums
 │
 ├─────────────► Album
 │                 │
 │                 ▼
 │             Album Details
 │                 │
 │                 ▼
 │               Songs
 │
 └─────────────► Song
                   │
                   ▼
                 Stream
```

---

# API Endpoints

| Method | Endpoint | Purpose |
|----------|---------------------------------------------|--------------------------------|
| GET | /api/v1/catalog/search | Search Artists, Albums and Songs |
| GET | /api/v1/catalog/artists | Browse Artists |
| GET | /api/v1/catalog/artists/{artistId} | View Artist Details |
| GET | /api/v1/catalog/albums | Browse Albums |
| GET | /api/v1/catalog/albums/{albumId} | View Album Details |
| GET | /api/v1/catalog/songs | Browse Songs |
| GET | /api/v1/catalog/songs/{songId} | View Song Details |
| GET | /api/v1/catalog/songs/{songId}/stream | Stream Song |

---

# 1. Global Search

## Endpoint

```http
GET /api/v1/catalog/search?q={query}
```

### Purpose

Search across

- Artists
- Albums
- Songs

using a single search box.

---

### Query Parameters

| Name | Type | Required | Description |
|------|------|----------|-------------|
| q | String | Yes | Search keyword |

---

### Response

```json
{
  "artists": [
    {
      "artistId": "uuid",
      "name": "Anirudh Ravichander"
    }
  ],
  "albums": [
    {
      "albumId": "uuid",
      "name": "Leo",
      "artistNames": [
        "Anirudh Ravichander"
      ]
    }
  ],
  "songs": [
    {
      "songId": "uuid",
      "title": "Naa Ready",
      "durationInSeconds": 245,
      "albumName": "Leo"
    }
  ]
}
```

---

### Business Rules

- Search only published Albums.
- Search only Songs belonging to published Albums.
- Artists are returned only if they have at least one published Album.

---

# 2. Browse Artists

## Endpoint

```http
GET /api/v1/catalog/artists
```

---

### Query Parameters

| Name | Description |
|------|-------------|
| page | Page number |
| size | Page size |
| sort | Sort field |

---

### Response

```json
{
  "content": [
    {
      "artistId": "uuid",
      "name": "Anirudh Ravichander",
      "roles": [
        "SINGER",
        "MUSIC_DIRECTOR"
      ]
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 150,
  "totalPages": 8
}
```

---

### Business Rules

- Return Artists who have at least one published Album.
- Support pagination.

---

# 3. Artist Details

## Endpoint

```http
GET /api/v1/catalog/artists/{artistId}
```

---

### Response

```json
{
  "artistId": "uuid",
  "name": "Anirudh Ravichander",
  "roles": [
    "SINGER",
    "MUSIC_DIRECTOR"
  ],
  "albums": [
    {
      "albumId": "uuid",
      "name": "Leo"
    },
    {
      "albumId": "uuid",
      "name": "Jailer"
    }
  ]
}
```

---

### Business Rules

- Return only published Albums.
- Hide draft Albums.

---

# 4. Browse Albums

## Endpoint

```http
GET /api/v1/catalog/albums
```

---

### Query Parameters

| Name | Description |
|------|-------------|
| page | Page number |
| size | Page size |
| sort | Sort field |

---

### Response

```json
{
  "content": [
    {
      "albumId": "uuid",
      "name": "Leo",
      "artistNames": [
        "Anirudh Ravichander"
      ]
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 40,
  "totalPages": 2
}
```

---

### Business Rules

- Return only published Albums.
- Support pagination.

---

# 5. Album Details

## Endpoint

```http
GET /api/v1/catalog/albums/{albumId}
```

---

### Response

```json
{
  "albumId": "uuid",
  "name": "Leo",
  "artists": [
    {
      "artistId": "uuid",
      "name": "Anirudh Ravichander"
    }
  ],
  "songs": [
    {
      "songId": "uuid",
      "title": "Naa Ready",
      "durationInSeconds": 245
    },
    {
      "songId": "uuid",
      "title": "Badass",
      "durationInSeconds": 210
    }
  ]
}
```

---

### Business Rules

- Album must be published.
- Return all Songs belonging to the Album.

---

# 6. Browse Songs

## Endpoint

```http
GET /api/v1/catalog/songs
```

---

### Query Parameters

| Name | Description |
|------|-------------|
| page | Page number |
| size | Page size |
| sort | Sort field |

---

### Response

```json
{
  "content": [
    {
      "songId": "uuid",
      "title": "Naa Ready",
      "albumName": "Leo",
      "artistNames": [
        "Anirudh Ravichander"
      ],
      "durationInSeconds": 245
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 500,
  "totalPages": 25
}
```

---

### Business Rules

- Return only Songs from published Albums.
- Support pagination.

---

# 7. Song Details

## Endpoint

```http
GET /api/v1/catalog/songs/{songId}
```

---

### Response

```json
{
  "songId": "uuid",
  "title": "Naa Ready",
  "durationInSeconds": 245,
  "album": {
    "albumId": "uuid",
    "name": "Leo"
  },
  "artists": [
    {
      "artistId": "uuid",
      "name": "Anirudh Ravichander"
    }
  ]
}
```

---

### Business Rules

- Song must belong to a published Album.

---

# 8. Stream Song

## Endpoint

```http
GET /api/v1/catalog/songs/{songId}/stream
```

---

### Response (V1)

```json
{
  "songId": "uuid",
  "audioUrl": "https://demo-storage.local/music/leo/naa-ready.mp3"
}
```

---

### Business Rules

- Song must belong to a published Album.
- Return the audio URL for playback.
- In V1, the URL is a demo/static URL stored in the database.
- Future versions will replace this with a generated pre-signed URL from object storage (e.g., Amazon S3 or MinIO) without changing the API contract.

---

# Common Business Rules

- Only published content is visible to consumers.
- Draft Albums are never exposed.
- Songs belonging to Draft Albums are never exposed.
- Pagination is mandatory for browse APIs.
- Search is case-insensitive.
- Search returns grouped results (Artists, Albums and Songs).

---

# Future Enhancements (Post V1)

The following enhancements are intentionally postponed:

- Fuzzy Search (Typo Tolerance)
- Search Ranking
- Full-text Search
- Elasticsearch / OpenSearch Integration
- Recommendations
- Trending Songs
- Recently Played
- Listening History
- Personalized Search Ranking

---

# V1 Consumer Journey

```text
User Opens App
        │
        ▼
 Home Screen
        │
        ▼
 Global Search
        │
 ┌──────┼──────────────┐
 ▼      ▼              ▼
Artist Album         Song
 ▼      ▼              │
 ▼      ▼              ▼
Albums Songs       Stream Song
 ▼
Songs
 ▼
Stream Song
```

---