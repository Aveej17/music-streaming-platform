package com.jeeva.musicstreaming.catalog.controller;

import com.jeeva.musicstreaming.catalog.application.services.CatalogQueryService;
import com.jeeva.musicstreaming.catalog.dto.details.AlbumDetailsResponse;
import com.jeeva.musicstreaming.catalog.dto.details.ArtistDetailsResponse;
import com.jeeva.musicstreaming.catalog.dto.details.SongDetailsResponse;
import com.jeeva.musicstreaming.catalog.dto.search.SearchResponse;
import com.jeeva.musicstreaming.catalog.dto.summary.AlbumSummaryResponse;
import com.jeeva.musicstreaming.catalog.dto.summary.ArtistSummaryResponse;
import com.jeeva.musicstreaming.catalog.dto.summary.SongSummaryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogQueryService catalogQueryService;

    @GetMapping("/search")
    public ResponseEntity<SearchResponse> search(
            @RequestParam String query) {

        log.info("Catalog search requested. query={}", query);

        return ResponseEntity.ok(
                catalogQueryService.search(query)
        );
    }

    @GetMapping("/artists")
    public ResponseEntity<Page<ArtistSummaryResponse>> browseArtists(
            @PageableDefault(
                    size = 20,
                    sort = "name"
            ) Pageable pageable) {

        log.info(
                "Browse artists requested. page={}, size={}, sort={}",
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort()
        );

        return ResponseEntity.ok(
                catalogQueryService.browseArtists(pageable)
        );
    }

    @GetMapping("/albums")
    public ResponseEntity<Page<AlbumSummaryResponse>> browseAlbums(
            @PageableDefault(
                    size = 20,
                    sort = "name"
            ) Pageable pageable) {

        log.info(
                "Browse albums requested. page={}, size={}, sort={}",
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort()
        );

        return ResponseEntity.ok(
                catalogQueryService.browseAlbums(pageable)
        );
    }

    @GetMapping("/songs")
    public ResponseEntity<Page<SongSummaryResponse>> browseSongs(
            @PageableDefault(
                    size = 20,
                    sort = "title"
            ) Pageable pageable) {

        log.info(
                "Browse songs requested. page={}, size={}, sort={}",
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort()
        );

        return ResponseEntity.ok(
                catalogQueryService.browseSongs(pageable)
        );
    }

    @GetMapping("/artists/{artistId}")
    public ResponseEntity<ArtistDetailsResponse> getArtist(
            @PathVariable UUID artistId) {

        log.info("Artist details requested. artistId={}", artistId);

        return ResponseEntity.ok(
                catalogQueryService.getArtist(artistId)
        );
    }

    @GetMapping("/albums/{albumId}")
    public ResponseEntity<AlbumDetailsResponse> getAlbum(
            @PathVariable UUID albumId) {

        log.info("Album details requested. albumId={}", albumId);

        return ResponseEntity.ok(
                catalogQueryService.getAlbum(albumId)
        );
    }

    @GetMapping("/songs/{songId}")
    public ResponseEntity<SongDetailsResponse> getSong(
            @PathVariable UUID songId) {

        log.info("Song details requested. songId={}", songId);

        return ResponseEntity.ok(
                catalogQueryService.getSong(songId)
        );
    }
}