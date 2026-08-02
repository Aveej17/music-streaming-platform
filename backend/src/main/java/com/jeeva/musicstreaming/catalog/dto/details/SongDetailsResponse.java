package com.jeeva.musicstreaming.catalog.dto.details;

import java.util.List;
import java.util.UUID;

public record SongDetailsResponse(

        UUID songId,

        String title,

        Integer durationInSeconds,

        UUID albumId,

        List<UUID> artistIds

) {
}