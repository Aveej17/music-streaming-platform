package com.jeeva.musicstreaming.catalog.domain.model;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Song {

    private final UUID songId;

    private String title;

    private Duration duration;

    private String streamUrl;

    private UUID albumId;

    private final List<UUID> artistIds;

    /**
     * Constructor for creating a new Song.
     */
    public Song(
            String title,
            Duration duration,
            String streamUrl,
            UUID albumId,
            List<UUID> artistIds) {

        this.songId = UUID.randomUUID();
        this.title = title;
        this.duration = duration;
        this.streamUrl = streamUrl;
        this.albumId = albumId;
        this.artistIds = new ArrayList<>(artistIds);
    }

    /**
     * Constructor for restoring an existing Song from persistence.
     */
    public Song(
            UUID songId,
            String title,
            Duration duration,
            String streamUrl,
            UUID albumId,
            List<UUID> artistIds) {

        this.songId = songId;
        this.title = title;
        this.duration = duration;
        this.streamUrl = streamUrl;
        this.albumId = albumId;
        this.artistIds = new ArrayList<>(artistIds);
    }

    public UUID getSongId() {
        return songId;
    }

    public String getTitle() {
        return title;
    }

    public Duration getDuration() {
        return duration;
    }

    public String getStreamUrl() { return streamUrl; }

    public UUID getAlbumId() {
        return albumId;
    }

    public List<UUID> getArtistIds() {
        return List.copyOf(artistIds);
    }

    public void addArtist(UUID artistId) {
        artistIds.add(artistId);
    }

    public void removeArtist(UUID artistId) {
        artistIds.remove(artistId);
    }
}