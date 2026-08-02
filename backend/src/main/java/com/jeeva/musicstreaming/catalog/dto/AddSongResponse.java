package com.jeeva.musicstreaming.catalog.dto;

import java.util.List;
import java.util.UUID;

public record AddSongResponse(

        UUID songId,

        String title,

        Integer durationInSeconds,

        String audioUrl,

        UUID albumId,

        List<UUID> artistIds

) {
}