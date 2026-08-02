package com.jeeva.musicstreaming.catalog.controller;

import com.jeeva.musicstreaming.catalog.application.AlbumService;
import com.jeeva.musicstreaming.catalog.dto.CreateAlbumRequest;
import com.jeeva.musicstreaming.catalog.dto.CreateAlbumResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/albums")
@RequiredArgsConstructor
public class AlbumController {

    private final AlbumService albumService;

    @PostMapping
    public ResponseEntity<CreateAlbumResponse> createAlbum(
            @Valid @RequestBody CreateAlbumRequest request) {

        log.info("Received create album request.");

        CreateAlbumResponse response =
                albumService.createAlbum(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @PutMapping("/{albumId}/publish")
    public ResponseEntity<Void> publishAlbum(
            @PathVariable UUID albumId) {

        log.info("Received publish album request. albumId={}", albumId);

        albumService.publishAlbum(albumId);

        return ResponseEntity.ok().build();
    }
}