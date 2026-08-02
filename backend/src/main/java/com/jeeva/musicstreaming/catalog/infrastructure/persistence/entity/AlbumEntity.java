package com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity;

import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "albums")
@Data
public class AlbumEntity {

    @Id
    private UUID albumId;

    @Column(nullable = false)
    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "album_artists",
            joinColumns = @JoinColumn(name = "album_id")
    )
    @Column(name = "artist_id", nullable = false)
    private List<UUID> artistIds = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "album_songs",
            joinColumns = @JoinColumn(name = "album_id")
    )
    @Column(name = "song_id")
    private List<UUID> songIds = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlbumStatus status;
}