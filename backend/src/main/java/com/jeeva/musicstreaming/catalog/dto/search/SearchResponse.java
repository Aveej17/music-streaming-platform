package com.jeeva.musicstreaming.catalog.dto.search;

import java.util.List;

public record SearchResponse(

        List<ArtistSearchResponse> artists,

        List<AlbumSearchResponse> albums,

        List<SongSearchResponse> songs
) {
}