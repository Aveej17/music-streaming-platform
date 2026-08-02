package com.jeeva.musicstreaming.catalog.controller;

import com.jeeva.musicstreaming.catalog.application.services.CatalogQueryService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogQueryService catalogQueryService;

    @GetMapping("/search")
    public ResponseEntity<SearchResponse> search(
            @RequestParam String q) {

        log.info("Catalog search requested. query={}", q);

        return ResponseEntity.ok(
                catalogQueryService.search(q)
        );
    }

    @GetMapping("/artists")
    public ResponseEntity<Page<ArtistSummaryResponse>> browseArtists(
            @PageableDefault(
                    size = 20,
                    sort = "name"
            ) Pageable pageable) {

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

        return ResponseEntity.ok(
                catalogQueryService.browseSongs(pageable)
        );
    }
}