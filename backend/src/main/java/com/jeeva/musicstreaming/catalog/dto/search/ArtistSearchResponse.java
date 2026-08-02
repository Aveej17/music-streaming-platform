package com.jeeva.musicstreaming.catalog.dto.search;

import java.util.UUID;

public record ArtistSearchResponse(

        UUID artistId,

        String name
) {
}