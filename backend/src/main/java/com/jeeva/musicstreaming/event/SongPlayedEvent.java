package com.jeeva.musicstreaming.event;

import java.time.Instant;
import java.util.UUID;

public record SongPlayedEvent(
        UUID eventId,
        UUID songId,
        Instant playedAt
) {
}