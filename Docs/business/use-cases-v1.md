# Music Streaming Platform - Business Use Cases (V1)

## Objective

Version 1 focuses on delivering a functional music streaming platform where:

- Administrators manage the music catalog.
- Users consume music and organize it into playlists.

Advanced features such as subscriptions, recommendations, social interactions, and notifications are intentionally postponed.

---

# Actors

## Administrator

Responsible for maintaining the music catalog.

Capabilities:

- Create Artist
- Update Artist
- Create Album
- Upload Song
- Publish Album
- Remove Album
- Remove Song

---

## User

Consumes the platform.

Capabilities:

- Register
- Login
- Search Songs
- Browse Artists
- Browse Albums
- View Song Details
- Stream Song
- Create Playlist
- Rename Playlist
- Delete Playlist
- Add Song to Playlist
- Remove Song from Playlist
- Reorder Playlist Songs

---

# Functional Use Cases

---

## UC-001 Register User

Actor:
- User

Description:
Create a new account.

Preconditions:
- Email must be unique.

Success:
- User account created.

---

## UC-002 Login

Actor:
- User

Description:
Authenticate using email and password.

Success:
- JWT Access Token returned.

---

## UC-003 Create Artist

Actor:
- Administrator

Description:
Create a new artist.

Business Rules:

- Artist name is required.
- Artist must have at least one role.
- Artist may have multiple roles.

Example:

- Singer
- Actor
- Lyricist
- Music Director

---

## UC-004 Create Album

Actor:
- Administrator

Description:
Create an album.

Business Rules:

- Album name is required.
- Album belongs to one or more artists.
- Album is initially unpublished.

---

## UC-005 Add Song to Album

Actor:
- Administrator

Description:

Upload a song into an album.

Business Rules:

- Song belongs to exactly one album.
- Song must reference one or more artists.
- Song cannot exist without an album.

---

## UC-006 Publish Album

Actor:
- Administrator

Description:

Publish an album.

Business Rules:

- Album must contain at least one song.
- Published albums become visible to users.

---

## UC-007 Browse Artists

Actor:
- User

Description:

View available artists.

---

## UC-008 Browse Albums

Actor:
- User

Description:

View published albums.

---

## UC-009 Browse Songs

Actor:
- User

Description:

Browse songs available for streaming.

Only published songs are visible.

---

## UC-010 Stream Song

Actor:
- User

Description:

Play a song.

Business Rules:

- Song must be published.
- Streaming URL is returned.

---

## UC-011 Create Playlist

Actor:
- User

Description:

Create a personal playlist.

Business Rules:

- Playlist belongs to exactly one user.
- Collaborative playlists are not supported in V1.

---

## UC-012 Rename Playlist

Actor:
- User

Description:

Rename an existing playlist.

Business Rules:

- User must own the playlist.

---

## UC-013 Delete Playlist

Actor:
- User

Description:

Delete a playlist.

Business Rules:

- Only the owner can delete it.

Deleting a playlist does not delete songs.

---

## UC-014 Add Song to Playlist

Actor:
- User

Description:

Add a song into a playlist.

Business Rules:

- Playlist must exist.
- Song must exist.
- Playlist owner must perform the action.
- Song order is preserved.

---

## UC-015 Remove Song from Playlist

Actor:
- User

Description:

Remove a song from a playlist.

Business Rules:

- Playlist owner must perform the action.

---

## UC-016 Reorder Playlist

Actor:
- User

Description:

Change the order of songs inside a playlist.

Business Rules:

- Playlist owner must perform the action.
- Song ordering is preserved.

---

# Business Rules

## User

- Users cannot modify the music catalog.
- Users own their playlists.
- Users may create multiple playlists.

---

## Artist

- One artist may have multiple roles.
- One artist may contribute to many songs.
- One song may have multiple artists.

---

## Album

- An album owns its songs.
- An album must contain at least one song before it can be published.
- Removing an album removes its songs.

---

## Song

- A song belongs to exactly one album.
- A song references one or more artists.
- Songs may belong to multiple playlists.

---

## Playlist

- Playlist belongs to one user.
- Playlist contains PlaylistItems.
- PlaylistItems reference Songs.
- Removing a playlist never removes songs.

---

# Out of Scope (V1)

The following features are intentionally postponed.

- Refresh Tokens
- OAuth Login
- User Subscription Plans
- Favorites
- Listening History
- Search Ranking
- Recommendations
- Download Songs
- Comments
- Ratings
- Followers
- Shared Playlists
- Collaborative Playlists
- Podcasts
- Notifications
- Lyrics Synchronization
- Offline Playback

---

# V1 Success Criteria

Version 1 is considered complete when:

- Users can register and log in.
- Administrators can manage the music catalog.
- Users can browse artists, albums, and songs.
- Users can stream published songs.
- Users can create and manage personal playlists.

This establishes the minimum viable product (MVP) for the Music Streaming Platform.