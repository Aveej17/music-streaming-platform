package com.jeeva.musicstreaming.catalog.dto.details;

import java.util.UUID;

public record AlbumSongResponse(

        UUID songId,

        String title,

        Integer durationInSeconds

) {
}