# Progress - 2026-08-03 (Day-06)
# React Client Development & End-to-End Navigation

---

# Goal

Started building the React client for the Music Streaming Platform.

Objective was **not** to build a production-ready frontend, but a lightweight client to consume the backend APIs and eventually verify the streaming implementation.

---

# Architecture Decisions

Decided to keep the frontend intentionally simple.

Avoided spending time on styling or reusable components until the application flow is complete.

Adopted the same philosophy followed in the backend.

> Get it working before making it beautiful.

---

# React Project Setup

Created the React application using Vite.

Installed dependencies

- axios
- react-router-dom

Configured

- Axios client
- React Router
- Environment variables
- Project folder structure

```
src

├── api
├── components
├── pages
├── routes
├── utils
└── App.jsx
```

---

# Logging

Introduced a lightweight frontend logger.

Added logging across pages for

- Navigation
- API requests
- API responses
- Errors

This mirrors the structured logging used in the Spring Boot backend and makes debugging significantly easier.

Example

```
INFO  [SearchPage] Search requested.

DEBUG [SearchPage] Query=leo

INFO  [SearchPage] Search completed.
```

---

# Login Page

Implemented a minimal login page.

Features

- Email input
- Password input
- Login button
- Calls backend authentication API
- Redirects to Search page on success
- Displays error on authentication failure

Integrated

- Axios
- React Router
- Logging

Resolved

- React Router default export issues
- Route configuration
- CORS configuration in Spring Security

---

# Search Page

Implemented the first consumer screen.

Features

- Search input
- Search button
- Calls

```
GET /catalog/search
```

Displays

- Artists
- Albums
- Songs

Added

- Loading state preparation
- Error logging
- Search response logging

---

# Navigation

Integrated React Router navigation.

Implemented navigation from

Search

↓

Artist Details

Album Details

Player

Verified correct route parameter extraction.

---

# Artist Details Page

Implemented the complete Artist Details flow.

Flow

```
artistId

↓

GET /catalog/artists/{artistId}

↓

Store Response

↓

Render
```

Displays

- Artist Name
- Roles
- Albums

Implemented navigation from

Artist

↓

Album

---

# Album Details Page

Implemented Album Details page.

Flow

```
albumId

↓

GET /catalog/albums/{albumId}

↓

Store Response

↓

Render
```

Displays

- Album Name
- Artists
- Songs

Implemented navigation

Artist

↓

Album

↓

Song

---

# Backend API Improvements

While building the frontend, identified improvements required in backend DTOs.

Realized returning only

```
artistIds
```

was insufficient for UI rendering.

Updated Album Details API to return

```
AlbumArtistResponse

artistId
name
```

instead of only UUIDs.

Benefits

- No additional frontend API calls
- Simpler rendering
- Cleaner API design
- DTOs better represent UI needs

---

# DTO Design Decision

Avoided reusing

```
ArtistSummaryResponse
```

inside Album Details.

Reason

Album Details only requires

- artistId
- name

and does not need roles.

Decided to design DTOs around the consumer screen rather than entity reuse.

---

# Frontend Learnings

Gained familiarity with

- useState
- useEffect
- useNavigate
- useParams
- Async API calls
- Component lifecycle
- State updates

Resolved several common React issues

- Infinite re-renders
- Incorrect imports
- Route configuration
- File naming issues
- Axios response handling
- State initialization

---

# V1 Scope Decision

Deliberately kept the Player feature minimal.

Decided **not** to implement

- Album navigation from Player
- Artist navigation
- Queue
- Next / Previous playback
- Shuffle
- Repeat
- Playlist support
- Lyrics
- Like/Favorite functionality

Reason

These features do not contribute to validating the streaming backend.

---

# Player Design Decision

Defined the V1 Player responsibility.

```
User clicks Song

↓

Player opens

↓

Song starts playing
```

Nothing more.

The Player should simply verify end-to-end playback.

---

# Current Application Flow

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

The frontend now mirrors the navigation flow of a real music streaming application.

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
- ✅ Cloudflare R2 Audio Upload

Consumer

- ✅ Search
- ✅ Browse Artists
- ✅ Browse Albums
- ✅ Browse Songs
- ✅ Artist Details
- ✅ Album Details
- ✅ Song Details

---

## Frontend

- ✅ Login
- ✅ Search
- ✅ Artist Details
- ✅ Album Details
- ✅ Navigation between screens

Player

- 🚧 Planned

Streaming

- 🚧 Planned

---

# Tomorrow

## Audio Streaming

Planned work

- Build Player page
- Design streaming endpoint
- Generate stream URL
- Integrate Cloudflare R2
- Implement audio playback
- Use browser `<audio>` element
- Verify end-to-end streaming