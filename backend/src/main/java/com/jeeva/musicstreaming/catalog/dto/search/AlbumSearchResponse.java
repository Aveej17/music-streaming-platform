package com.jeeva.musicstreaming.catalog.dto.search;

import java.util.List;
import java.util.UUID;

public record AlbumSearchResponse(

        UUID albumId,

        String name,

        List<UUID> artistIds
) {
}