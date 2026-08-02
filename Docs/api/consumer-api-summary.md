# Consumer Catalog API Documentation

This document describes the consumer-facing APIs implemented during Day-04.

**Base URL**

```
/api/v1/catalog
```

All endpoints require a valid JWT Bearer Token.

---

# Search

## Search Catalog

Searches across artists, albums and songs.

### Endpoint

```http
GET /api/v1/catalog/search
```

### Query Parameters

| Name | Type | Required | Description |
|------|------|----------|-------------|
| query | String | Yes | Search keyword |

### Example

```http
GET /api/v1/catalog/search?query=ar
```

### Response

```json
{
  "artists": [
    {
      "artistId": "uuid",
      "name": "A.R. Rahman"
    }
  ],
  "albums": [
    {
      "albumId": "uuid",
      "name": "Rockstar",
      "artistIds": [
        "uuid"
      ]
    }
  ],
  "songs": [
    {
      "songId": "uuid",
      "title": "Kun Faya Kun",
      "durationInSeconds": 480,
      "albumId": "uuid"
    }
  ]
}
```

---

# Browse Artists

Returns paginated artists.

### Endpoint

```http
GET /api/v1/catalog/artists
```

### Query Parameters

| Name | Default | Description |
|------|---------|-------------|
| page | 0 | Page number |
| size | 20 | Page size |
| sort | name | Sort field |

### Supported Sort Fields

- name

### Example

```http
GET /api/v1/catalog/artists?page=0&size=20&sort=name,asc
```

### Response

```json
{
  "content": [
    {
      "artistId": "uuid",
      "name": "A.R. Rahman",
      "roles": [
        "MUSIC_DIRECTOR"
      ]
    }
  ]
}
```

---

# Browse Albums

Returns published albums.

### Endpoint

```http
GET /api/v1/catalog/albums
```

### Query Parameters

| Name | Default |
|------|---------|
| page | 0 |
| size | 20 |
| sort | name |

### Supported Sort Fields

- name
- status

### Example

```http
GET /api/v1/catalog/albums?page=0&size=20&sort=name,asc
```

### Response

```json
{
  "content": [
    {
      "albumId": "uuid",
      "name": "Rockstar",
      "status": "PUBLISHED",
      "artistIds": [
        "uuid"
      ],
      "songCount": 8
    }
  ]
}
```

---

# Browse Songs

Returns published songs.

### Endpoint

```http
GET /api/v1/catalog/songs
```

### Query Parameters

| Name | Default |
|------|---------|
| page | 0 |
| size | 20 |
| sort | title |

### Supported Sort Fields

- title
- durationInSeconds

### Example

```http
GET /api/v1/catalog/songs?page=0&size=20&sort=title,asc
```

### Response

```json
{
  "content": [
    {
      "songId": "uuid",
      "title": "Kun Faya Kun",
      "durationInSeconds": 480,
      "albumId": "uuid",
      "artistIds": [
        "uuid"
      ]
    }
  ]
}
```

---

# Artist Details

Returns complete information about an artist.

### Endpoint

```http
GET /api/v1/catalog/artists/{artistId}
```

### Path Variables

| Name | Description |
|------|-------------|
| artistId | Artist UUID |

### Example

```http
GET /api/v1/catalog/artists/cc2d7c4b-a80c-47b2-8ef5-acde11111111
```

### Response

```json
{
  "artistId": "uuid",
  "name": "A.R. Rahman",
  "roles": [
    "MUSIC_DIRECTOR",
    "SINGER"
  ],
  "albums": [
    {
      "albumId": "uuid",
      "name": "Rockstar"
    },
    {
      "albumId": "uuid",
      "name": "Dil Se"
    }
  ]
}
```

---

# Album Details

Returns album information along with its songs.

### Endpoint

```http
GET /api/v1/catalog/albums/{albumId}
```

### Path Variables

| Name | Description |
|------|-------------|
| albumId | Album UUID |

### Example

```http
GET /api/v1/catalog/albums/ab2d7c4b-a80c-47b2-8ef5-acde11111111
```

### Response

```json
{
  "albumId": "uuid",
  "name": "Rockstar",
  "status": "PUBLISHED",
  "artistIds": [
    "uuid"
  ],
  "songs": [
    {
      "songId": "uuid",
      "title": "Kun Faya Kun",
      "durationInSeconds": 480
    },
    {
      "songId": "uuid",
      "title": "Nadaan Parindey",
      "durationInSeconds": 460
    }
  ]
}
```

---

# Song Details

Returns details about a single song.

### Endpoint

```http
GET /api/v1/catalog/songs/{songId}
```

### Path Variables

| Name | Description |
|------|-------------|
| songId | Song UUID |

### Example

```http
GET /api/v1/catalog/songs/5cb90e8d-6dd8-42df-bb85-acde11111111
```

### Response

```json
{
  "songId": "uuid",
  "title": "Kun Faya Kun",
  "durationInSeconds": 480,
  "albumId": "uuid",
  "artistIds": [
    "uuid"
  ]
}
```

---

# Pagination

Supported by

- Browse Artists
- Browse Albums
- Browse Songs

Example

```http
?page=0&size=20
```

---

# Sorting

Examples

```http
?sort=name,asc
```

```http
?sort=title,desc
```

Invalid sort fields return **400 Bad Request**.

---

# Authentication

Every endpoint requires

```
Authorization: Bearer <JWT_TOKEN>
```

---

# Consumer API Summary

| Method | Endpoint | Description |
|---------|----------|-------------|
| GET | `/catalog/search` | Search artists, albums and songs |
| GET | `/catalog/artists` | Browse artists |
| GET | `/catalog/albums` | Browse published albums |
| GET | `/catalog/songs` | Browse published songs |
| GET | `/catalog/artists/{artistId}` | Get artist details |
| GET | `/catalog/albums/{albumId}` | Get album details |
| GET | `/catalog/songs/{songId}` | Get song details |