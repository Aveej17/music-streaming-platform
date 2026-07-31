package com.jeeva.musicstreaming.catalog.dto;

import com.jeeva.musicstreaming.catalog.domain.enums.ArtistRole;

import java.util.Set;
import java.util.UUID;

public record CreateArtistResponse(

        UUID artistId,

        String name,

        Set<ArtistRole> roles

) {
}