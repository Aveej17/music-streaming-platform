package com.jeeva.musicstreaming.catalog.domain.model;

import java.util.List;
import java.util.UUID;

public class Playlist {

    private final UUID playlistId;

    private final UUID ownerId;

    private String name;

    private final List<PlaylistItem> items;

    public Playlist(UUID playlistId, UUID ownerId, List<PlaylistItem> items) {
        this.playlistId = playlistId;
        this.ownerId = ownerId;
        this.items = items;
    }

    // constructors...
}