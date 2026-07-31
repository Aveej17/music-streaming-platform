package com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity;

import com.jeeva.musicstreaming.catalog.domain.enums.ArtistRole;
import jakarta.persistence.*;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "artists")
@Data
public class ArtistEntity {

    @Id
    private UUID artistId;

    @Column(nullable = false, length = 150)
    private String name;

    @ElementCollection(targetClass = ArtistRole.class, fetch = FetchType.EAGER)
    @CollectionTable(
            name = "artist_roles",
            joinColumns = @JoinColumn(name = "artist_id")
    )
    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<ArtistRole> roles = new HashSet<>();
}