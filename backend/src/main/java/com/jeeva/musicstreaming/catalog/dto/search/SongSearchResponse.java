package com.jeeva.musicstreaming.catalog.dto.search;

import java.util.UUID;

public record SongSearchResponse(

        UUID songId,

        String title,

        Integer durationInSeconds,

        UUID albumId
) {
}