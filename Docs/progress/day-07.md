# Progress - 2026-08-04 (Day-07)
# Audio Streaming MVP

---

# Goal

Complete the end-to-end music streaming flow.

Objective

```
User clicks a song

↓

Player opens

↓

Song starts playing
```

Successfully achieved the first playable MVP.

---

# Architecture Decision

Made an important architectural decision for V1.

Instead of proxying audio through the backend,

```
Client

↓

Spring Boot

↓

Cloudflare R2
```

the application now follows

```
Client

↓

Spring Boot

↓

Signed URL

↓

Cloudflare R2
```

Benefits

- Reduced backend load
- Better scalability
- Native browser streaming
- CDN optimized delivery

---

# Streaming Module

Introduced a dedicated Streaming module.

```
streaming

├── controller
├── service
├── dto
└── exception
```

Separated streaming responsibilities from Catalog operations.

Catalog remains responsible for metadata.

Streaming becomes responsible for playback.

---

# Streaming API

Implemented

```
GET /api/v1/stream/{songId}
```

Flow

```
songId

↓

Song Repository

↓

Storage Key

↓

Cloudflare R2

↓

Signed URL

↓

Frontend
```

---

# Storage Layer Enhancements

Extended StorageService.

Added

```
generateSignedUrl(String objectKey)
```

CloudflareR2StorageService now supports

- Upload
- Delete
- Signed URL generation

---

# Cloudflare R2 Presigned URLs

Integrated AWS SDK Presigner.

Implemented

- GetObjectRequest
- GetObjectPresignRequest
- Presigned URL generation
- Configurable expiration

Added

```
S3Presigner
```

alongside

```
S3Client
```

---

# Storage Configuration

Updated StorageConfiguration.

Configured

- S3Client
- S3Presigner

Both reuse

- Endpoint
- Credentials
- Region

---

# Player Screen

Implemented Player page.

Route

```
/player/{songId}
```

Responsibilities

- Load song metadata
- Request streaming URL
- Render browser audio player

Player intentionally remains minimal for V1.

---

# Frontend Streaming

Created

```
streamApi.js
```

Introduced

```
getStreamUrl(songId)
```

Separated streaming APIs from catalog APIs.

Project structure now follows

```
authApi

catalogApi

streamApi
```

---

# Audio Playback

Integrated browser audio player.

```
<audio
    controls
    autoPlay
    src={streamUrl}
/>
```

Browser now handles

- Playback
- Pause
- Seeking
- Buffering
- Volume

without additional frontend logic.

---

# Logging

Added structured logging for Player.

Logs include

- Player initialization
- Song retrieval
- Stream URL generation
- Playback readiness

---

# Validation Improvements

Improved upload validation.

Handled

```
MaxUploadSizeExceededException
```

Recognized separation between

Infrastructure validation

and

Business validation

---

# Design Decisions

Deliberately postponed

- Queue
- Playlist
- Shuffle
- Repeat
- Previous / Next
- Album artwork
- Lyrics
- Analytics
- Play count
- Recommendations

Reason

Keep Player focused on a single responsibility.

```
Play the selected song.
```

---

# Future Streaming Enhancements

Identified future work.

Analytics

- Play count
- Region wise plays
- Device analytics
- Trending songs

Streaming

- HTTP Range understanding
- Buffering internals
- CDN optimization
- Adaptive streaming

Architecture already supports these enhancements without changing the Player API.

---

# Current Product Status

## Backend

Authentication

- ✅ Register
- ✅ Login

Admin

- ✅ Create Artist
- ✅ Create Album
- ✅ Add Song
- ✅ Publish Album
- ✅ Upload Audio
- ✅ Cloudflare R2 Integration

Consumer

- ✅ Search
- ✅ Browse
- ✅ Artist Details
- ✅ Album Details
- ✅ Song Details

Streaming

- ✅ Generate Signed URL

---

## Frontend

- ✅ Login
- ✅ Search
- ✅ Artist Details
- ✅ Album Details
- ✅ Player
- ✅ End-to-End Playback

---

# MVP Achieved

Complete application flow

```
Admin Upload

↓

Cloudflare R2

↓

Consumer Search

↓

Artist / Album

↓

Song

↓

Player

↓

Signed URL

↓

Cloudflare R2

↓

🎵 Music Plays
```

---

# Next Learning Goal

Deep dive into

- HTTP Range Requests
- Partial Content (206)
- Browser buffering
- Seeking implementation
- Streaming internals