package com.jeeva.musicstreaming.streaming.controller;

import com.jeeva.musicstreaming.streaming.dto.StreamResponse;
import com.jeeva.musicstreaming.streaming.service.StreamingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/stream")
public class StreamingController {

    private final StreamingService streamingService;

    @GetMapping("/{songId}")
    public StreamResponse streamSong(
            @PathVariable UUID songId
    ) {

        return streamingService.streamSong(songId);

    }
}