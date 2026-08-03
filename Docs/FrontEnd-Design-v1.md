# Frontend Design - V1
# Music Streaming Platform

---

# Goal

Build a lightweight React client to consume the backend APIs and validate the end-to-end music streaming workflow.

The frontend prioritizes functionality over visual design.

---

# Technology Stack

- React
- Vite
- React Router
- Axios

---

# Project Structure

```
src

├── api
│   ├── axiosClient.js
│   ├── authApi.js
│   └── catalogApi.js
│
├── pages
│   ├── Login.jsx
│   ├── Search.jsx
│   ├── ArtistDetails.jsx
│   ├── AlbumDetails.jsx
│   └── Player.jsx
│
├── routes
│   └── AppRoutes.jsx
│
├── utils
│   └── logger.js
│
└── App.jsx
```

---

# Navigation Flow

```
Login

↓

Search

↓

Artist Details

↕

Album Details

↓

Player
```

---

# Screen Responsibilities

## Login

Route

```
/login
```

Purpose

Authenticate user.

Consumes

```
POST /api/v1/auth/login
```

Success

- Store JWT
- Redirect to Search

Failure

- Display authentication error

---

## Search

Route

```
/search
```

Purpose

Search across the music catalog.

Consumes

```
GET /api/v1/catalog/search
```

Displays

- Artists
- Albums
- Songs

Navigation

Artist

↓

Artist Details

Album

↓

Album Details

Song

↓

Player

---

## Artist Details

Route

```
/artists/{artistId}
```

Purpose

Display artist information.

Consumes

```
GET /api/v1/catalog/artists/{artistId}
```

Displays

- Artist Name
- Roles
- Albums

Navigation

Album

↓

Album Details

---

## Album Details

Route

```
/albums/{albumId}
```

Purpose

Display album information.

Consumes

```
GET /api/v1/catalog/albums/{albumId}
```

Displays

- Album Name
- Artists
- Songs

Navigation

Artist

↓

Artist Details

Song

↓

Player

---

## Player

Route

```
/player/{songId}
```

Purpose

Play the selected song.

Consumes

```
GET /api/v1/catalog/songs/{songId}
```

Future

```
GET /api/v1/stream/{songId}
```

Displays

- Song Title
- Browser Audio Player

V1 Responsibility

```
User clicks song

↓

Song starts playing
```

No additional playback features.

---

# API Integration

## Authentication

```
POST /api/v1/auth/login
```

Used by

- Login

---

## Catalog

```
GET /catalog/search
```

Used by

- Search

---

```
GET /catalog/artists/{id}
```

Used by

- Artist Details

---

```
GET /catalog/albums/{id}
```

Used by

- Album Details

---

```
GET /catalog/songs/{id}
```

Used by

- Player

---

# State Management

Current approach

React Local State

```
useState
```

Lifecycle

```
useEffect
```

Navigation

```
useNavigate
```

Route Parameters

```
useParams
```

Global state management is intentionally deferred until required.

---

# Logging

Structured logging implemented across every page.

Example

```
INFO  [SearchPage] Search requested.

DEBUG [SearchPage] Query=leo

INFO  [SearchPage] Search completed.
```

Purpose

- API debugging
- Navigation debugging
- Development diagnostics

---

# Design Principles

## Keep It Simple

Frontend exists to validate backend functionality.

Avoid premature optimization.

---

## Build Vertically

Each screen is completed independently.

```
Route

↓

API

↓

State

↓

Render

↓

Navigation
```

---

## Functional Before Beautiful

Focus order

```
Working

↓

Correct

↓

Reusable

↓

Beautiful
```

---

# V1 Scope

Included

- Login
- Search
- Artist Details
- Album Details
- Player
- Audio Streaming

Excluded

- Playlist
- Queue
- Shuffle
- Repeat
- Lyrics
- Favorites
- Recommendations
- Album Artwork
- Notifications

---

# Future Improvements

- Reusable Card Components
- Loading Skeletons
- Global Error Boundary
- Authentication Context
- Refresh Token Handling
- Responsive Design
- Theme Support
- Playback Queue
- Player Controls