package com.jeeva.musicstreaming.catalog.controller;

import com.jeeva.musicstreaming.catalog.application.ArtistService;
import com.jeeva.musicstreaming.catalog.dto.CreateArtistRequest;
import com.jeeva.musicstreaming.catalog.dto.CreateArtistResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    @PostMapping
    public ResponseEntity<CreateArtistResponse> createArtist(
            @Valid @RequestBody CreateArtistRequest request) {

        log.info("Received request to create artist. name={}", request.name());

        CreateArtistResponse response =
                artistService.createArtist(request);

        log.info("Artist created successfully. artistId={}",
                response.artistId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}