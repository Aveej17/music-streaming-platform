package com.jeeva.musicstreaming.streaming.service;

import com.jeeva.musicstreaming.catalog.domain.model.Song;
import com.jeeva.musicstreaming.catalog.domain.repository.SongRepository;
import com.jeeva.musicstreaming.catalog.exception.SongNotFoundException;
import com.jeeva.musicstreaming.storage.service.StorageService;
import com.jeeva.musicstreaming.streaming.dto.StreamResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StreamingServiceImpl
        implements StreamingService {

    private final SongRepository songRepository;

    private final StorageService storageService;

    @Override
    public StreamResponse streamSong(UUID songId) {

        log.info("Streaming requested. songId={}", songId);

        Song song = songRepository
                .findVisibleById(songId)
                .orElseThrow(() -> new SongNotFoundException(songId));

        String streamUrl =
                storageService.generateSignedUrl(
                        song.getStreamUrl()
                );

        log.info("Streaming URL generated. songId={}", songId);

        return new StreamResponse(streamUrl);
    }
}