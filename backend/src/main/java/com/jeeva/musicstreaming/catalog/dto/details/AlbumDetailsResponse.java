package com.jeeva.musicstreaming.catalog.dto.details;

import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;
import com.jeeva.musicstreaming.catalog.dto.summary.AlbumArtistResponse;

import java.util.List;
import java.util.UUID;

public record AlbumDetailsResponse(

        UUID albumId,

        String name,

        AlbumStatus status,

        List<AlbumArtistResponse> albumArtistResponse,

        List<AlbumSongResponse> songs

) {
}