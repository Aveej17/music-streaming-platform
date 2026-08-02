package com.jeeva.musicstreaming.catalog.domain.model;

import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;
import com.jeeva.musicstreaming.catalog.exception.AlbumCannotBePublishedException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Album {
    private final UUID albumId;
    private String name;
    private final List<UUID> songIds;
    private final List<UUID> artistIds;
    private AlbumStatus status;


    public Album(
            String name,
            List<UUID> artistIds
    ) {
        this.albumId = UUID.randomUUID();
        this.name = name;
        this.artistIds = new ArrayList<>(artistIds);
        this.songIds = new ArrayList<>();
        this.status = AlbumStatus.DRAFT;
    }

    public Album(
            UUID albumId,
            String name,
            List<UUID> songIds,
            List<UUID> artistIds,
            AlbumStatus status) {
        this.albumId = albumId;
        this.name = name;
        this.songIds = new ArrayList<>(songIds);
        this.artistIds = new ArrayList<>(artistIds);
        this.status = status;
    }


    public List<UUID> getArtistIds() {
        return List.copyOf(artistIds);
    }

    public UUID getAlbumId() {
        return albumId;
    }

    public String getName() {
        return name;
    }

    public List<UUID> getSongIds() {
        return List.copyOf(songIds);
    }

    public AlbumStatus getStatus() {
        return status;
    }

    public void addSong(UUID songId) {
        this.songIds.add(songId);
    }

    public void publish() {

        if (status == AlbumStatus.PUBLISHED) {
            return;
        }

        if (songIds.isEmpty()) {
            throw new AlbumCannotBePublishedException(albumId);
        }

        status = AlbumStatus.PUBLISHED;
    }
}
