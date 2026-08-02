package com.jeeva.musicstreaming.catalog.dto.details;

import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;

import java.util.List;
import java.util.UUID;

public record AlbumDetailsResponse(

        UUID albumId,

        String name,

        AlbumStatus status,

        List<UUID> artistIds,

        List<AlbumSongResponse> songs

) {
}