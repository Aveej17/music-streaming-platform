package com.jeeva.musicstreaming.catalog.domain.model;

import com.jeeva.musicstreaming.catalog.domain.enums.ArtistRole;

import java.util.Set;
import java.util.UUID;

public class Artist {
    private final UUID artistId;
    private String name;
    private Set<ArtistRole> roles;

    public Artist(String name,  Set<ArtistRole> roles) {
        this.artistId = UUID.randomUUID();
        this.name = name;
        this.roles = roles;
    }

    public Artist(
            UUID artistId,
            String name,
            Set<ArtistRole> roles) {

        this.artistId = artistId;
        this.name = name;
        this.roles = roles;
    }

    public UUID getArtistId() {
        return artistId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public Set<ArtistRole> getRoles() {
        return Set.copyOf(roles);
    }

    public void setRoles(Set<ArtistRole> roles) {
        this.roles = Set.copyOf(roles);
    }

    public void addRole(ArtistRole role) {
        roles.add(role);
    }

    public void removeRole(ArtistRole role) {
        roles.remove(role);
    }
}
