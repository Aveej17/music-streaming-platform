package com.jeeva.musicstreaming.catalog.dto.summary;

import java.util.UUID;

public record AlbumArtistResponse(

        UUID artistId,

        String name

) {
}