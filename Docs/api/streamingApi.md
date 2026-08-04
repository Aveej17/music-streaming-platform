# Streaming API Documentation

---

# Module

Streaming

Purpose

Generate temporary signed URLs for audio playback.

The backend never streams audio directly.

Cloudflare R2 serves the audio content.

---

# Endpoint

```
GET /api/v1/stream/{songId}
```

---

# Description

Returns a temporary signed URL that allows the client to stream the requested audio file.

---

# Authentication

Required

Bearer JWT

---

# Path Parameters

| Name | Type | Description |
|------|------|-------------|
| songId | UUID | Unique identifier of the song |

---

# Successful Response

HTTP

```
200 OK
```

Response

```json
{
    "streamUrl": "https://signed-url..."
}
```

---

# Response Fields

| Field | Type | Description |
|--------|------|-------------|
| streamUrl | String | Temporary Cloudflare R2 signed URL |

---

# Error Responses

## Song Not Found

```
404 Not Found
```

```json
{
    "message": "Song not found."
}
```

---

## Unauthorized

```
401 Unauthorized
```

---

## Forbidden

```
403 Forbidden
```

---

## Internal Server Error

```
500 Internal Server Error
```

---

# Request Flow

```
Player

↓

GET /stream/{songId}

↓

StreamingController

↓

StreamingService

↓

SongRepository

↓

Retrieve Storage Key

↓

Cloudflare R2

↓

Generate Signed URL

↓

Return URL
```

---

# Client Playback Flow

```
Player

↓

GET /catalog/songs/{songId}

↓

Render Song Information

↓

GET /stream/{songId}

↓

Receive Signed URL

↓

<audio controls autoPlay src="signed-url"/>
```

---

# Responsibilities

Backend

- Authenticate user
- Validate song
- Generate signed URL

Cloudflare R2

- Deliver audio
- Support buffering
- Support seeking
- Handle HTTP Range Requests

Browser

- Play audio
- Pause
- Seek
- Volume
- Buffer management

---

# Design Decisions

The backend does **not** proxy audio bytes.

Advantages

- Lower backend bandwidth
- Better scalability
- CDN optimized delivery
- Native browser streaming support

---

# Future Enhancements

Planned

- Streaming analytics
- Play count
- Region analytics
- Device analytics
- Kafka events
- CDN optimization
- Signed URL expiration policies