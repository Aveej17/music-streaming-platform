package com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "songs")
@Data
public class SongEntity {

    @Id
    private UUID songId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Integer durationInSeconds;

    @Column(nullable = false)
    private String audioUrl;

    @Column(nullable = false)
    private UUID albumId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "song_artists",
            joinColumns = @JoinColumn(name = "song_id")
    )
    @Column(name = "artist_id")
    private List<UUID> artistIds = new ArrayList<>();
}