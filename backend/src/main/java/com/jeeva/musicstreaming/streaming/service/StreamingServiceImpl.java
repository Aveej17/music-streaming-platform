package com.jeeva.musicstreaming.streaming.service;

import com.jeeva.musicstreaming.catalog.domain.model.Song;
import com.jeeva.musicstreaming.catalog.domain.repository.SongRepository;
import com.jeeva.musicstreaming.catalog.exception.SongNotFoundException;
import com.jeeva.musicstreaming.event.SongPlayedEvent;
import com.jeeva.musicstreaming.kafka.producer.SongPlayedEventPublisher;
import com.jeeva.musicstreaming.storage.service.StorageService;
import com.jeeva.musicstreaming.streaming.dto.StreamResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StreamingServiceImpl implements StreamingService {

    private final SongRepository songRepository;
    private final StorageService storageService;
    private final SongPlayedEventPublisher songPlayedEventPublisher;

    @Override
    public StreamResponse streamSong(UUID songId) {

        log.info(
                "Streaming requested. songId={}",
                songId
        );

        Song song = songRepository
                .findVisibleById(songId)
                .orElseThrow(() -> {
                    log.warn(
                            "Song not found or not visible. songId={}",
                            songId
                    );

                    return new SongNotFoundException(songId);
                });

        String streamUrl =
                storageService.generateSignedUrl(
                        song.getStreamUrl()
                );

        log.debug(
                "Signed streaming URL generated. songId={}",
                songId
        );

        SongPlayedEvent event =
                new SongPlayedEvent(
                        UUID.randomUUID(),
                        songId,
                        Instant.now()
                );

        songPlayedEventPublisher.publish(event);

        log.debug(
                "SongPlayedEvent queued for publishing. eventId={}, songId={}",
                event.eventId(),
                songId
        );

        return new StreamResponse(streamUrl);
    }
}
