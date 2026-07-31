package com.jeeva.musicstreaming.catalog.domain.model;

import java.time.Instant;
import java.util.UUID;

public class PlaylistItem {

    private final UUID playlistItemId;

    private final UUID songId;

    private int position;

    private final Instant addedAt;

    /**
     * New Playlist Item
     */
    public PlaylistItem(
            UUID songId,
            int position) {

        this.playlistItemId = UUID.randomUUID();
        this.songId = songId;
        this.position = position;
        this.addedAt = Instant.now();
    }

    /**
     * Restore Playlist Item
     */
    public PlaylistItem(
            UUID playlistItemId,
            UUID songId,
            int position,
            Instant addedAt) {

        this.playlistItemId = playlistItemId;
        this.songId = songId;
        this.position = position;
        this.addedAt = addedAt;
    }

    public UUID getPlaylistItemId() {
        return playlistItemId;
    }

    public UUID getSongId() {
        return songId;
    }

    public int getPosition() {
        return position;
    }

    public Instant getAddedAt() {
        return addedAt;
    }

    public void moveTo(int newPosition) {
        this.position = newPosition;
    }
}