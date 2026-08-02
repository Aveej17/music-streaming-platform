package com.jeeva.musicstreaming.catalog.dto.details;

import com.jeeva.musicstreaming.catalog.domain.enums.ArtistRole;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public record ArtistDetailsResponse(

        UUID artistId,

        String name,

        Set<ArtistRole> roles,

        List<ArtistAlbumResponse> albums

) {
}