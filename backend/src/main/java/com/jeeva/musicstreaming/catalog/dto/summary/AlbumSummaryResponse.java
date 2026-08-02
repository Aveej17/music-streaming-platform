package com.jeeva.musicstreaming.catalog.dto.summary;

import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;

import java.util.List;
import java.util.UUID;

public record AlbumSummaryResponse(

        UUID albumId,

        String name,

        AlbumStatus status,

        List<UUID> artistIds,

        int songCount

) {
}