package com.jeeva.musicstreaming.catalog.controller;

import com.jeeva.musicstreaming.catalog.application.SongService;
import com.jeeva.musicstreaming.catalog.dto.AddSongRequest;
import com.jeeva.musicstreaming.catalog.dto.AddSongResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/albums/{albumId}/songs")
@RequiredArgsConstructor
@Slf4j
public class SongController {

    private final SongService songService;

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<AddSongResponse> addSong(

            @PathVariable UUID albumId,

            @Valid
            @ModelAttribute AddSongRequest request) {

        log.info("Received add song request.");

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(songService.addSong(albumId, request));
    }
}