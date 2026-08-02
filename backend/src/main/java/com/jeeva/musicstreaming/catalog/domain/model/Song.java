package com.jeeva.musicstreaming.catalog.domain.model;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Song {

    private final UUID songId;

    private String title;

    private Integer durationInSeconds;

    private String audioUrl;

    private UUID albumId;

    private final List<UUID> artistIds;

    /**
     * Constructor for creating a new Song.
     */
    public Song(
            String title,
            int durationInSeconds,
            String streamUrl,
            UUID albumId,
            List<UUID> artistIds) {

        this.songId = UUID.randomUUID();
        this.title = title;
        this.durationInSeconds = durationInSeconds;
        this.audioUrl = streamUrl;
        this.albumId = albumId;
        this.artistIds = new ArrayList<>(artistIds);
    }

    /**
     * Constructor for restoring an existing Song from persistence.
     */
    public Song(
            UUID songId,
            String title,
            int  durationInSeconds,
            String audioUrl,
            UUID albumId,
            List<UUID> artistIds) {

        this.songId = songId;
        this.title = title;
        this.durationInSeconds = durationInSeconds;
        this.audioUrl = audioUrl;
        this.albumId = albumId;
        this.artistIds = new ArrayList<>(artistIds);
    }

    public UUID getSongId() {
        return songId;
    }

    public String getTitle() {
        return title;
    }

    public int getDuration() {
        return durationInSeconds;
    }

    public String getStreamUrl() { return audioUrl; }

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

    public Integer getDurationInSeconds() {
        return  durationInSeconds;
    }

    public String getAudioUrl() {
        return audioUrl;
    }
}