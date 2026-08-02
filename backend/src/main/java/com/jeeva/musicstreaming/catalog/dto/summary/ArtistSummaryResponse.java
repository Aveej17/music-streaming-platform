package com.jeeva.musicstreaming.catalog.dto.summary;

import com.jeeva.musicstreaming.catalog.domain.enums.ArtistRole;

import java.util.Set;
import java.util.UUID;

public record ArtistSummaryResponse(

        UUID artistId,

        String name,

        Set<ArtistRole> roles

) {
}