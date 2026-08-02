package com.jeeva.musicstreaming.catalog.application.services;

import com.jeeva.musicstreaming.catalog.dto.details.AlbumDetailsResponse;
import com.jeeva.musicstreaming.catalog.dto.details.ArtistDetailsResponse;
import com.jeeva.musicstreaming.catalog.dto.details.SongDetailsResponse;
import com.jeeva.musicstreaming.catalog.dto.search.SearchResponse;
import com.jeeva.musicstreaming.catalog.dto.summary.AlbumSummaryResponse;
import com.jeeva.musicstreaming.catalog.dto.summary.ArtistSummaryResponse;
import com.jeeva.musicstreaming.catalog.dto.summary.SongSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CatalogQueryService {

    SearchResponse search(String query);

    Page<ArtistSummaryResponse> browseArtists(Pageable pageable);

    Page<AlbumSummaryResponse> browseAlbums(Pageable pageable);

    Page<SongSummaryResponse> browseSongs(Pageable pageable);

    ArtistDetailsResponse getArtist(UUID artistId);

    AlbumDetailsResponse getAlbum(UUID albumId);

    SongDetailsResponse getSong(UUID songId);

}