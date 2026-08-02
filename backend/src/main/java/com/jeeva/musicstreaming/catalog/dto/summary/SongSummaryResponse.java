package com.jeeva.musicstreaming.catalog.dto.summary;

import java.util.List;
import java.util.UUID;

public record SongSummaryResponse(

        UUID songId,

        String title,

        Integer durationInSeconds,

        UUID albumId,

        List<UUID> artistIds

) {
}