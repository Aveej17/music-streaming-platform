package com.jeeva.musicstreaming.catalog.dto;

import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;

import java.util.List;
import java.util.UUID;

public record CreateAlbumResponse(

        UUID albumId,

        String name,

        List<UUID> artistIds,

        AlbumStatus status

) {
}