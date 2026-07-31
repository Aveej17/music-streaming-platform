package com.jeeva.musicstreaming.catalog.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Album {
    UUID albumId;
    String name;
    private final List<UUID> songIds;

    Album(String name, List<UUID> songIds) {
        this.albumId = UUID.randomUUID();
        this.name = name;
        this.songIds = new ArrayList<>(songIds);
    }

    Album(UUID albumId, String name, List<UUID> songIds) {
        this.albumId = albumId;
        this.name = name;
        this.songIds = new ArrayList<>(songIds);
    }
}
