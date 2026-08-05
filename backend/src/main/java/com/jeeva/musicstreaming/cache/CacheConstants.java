package com.jeeva.musicstreaming.cache;

import java.time.Duration;

public final class CacheConstants {

    private CacheConstants() {
    }

    public static final Duration ARTIST_TTL = Duration.ofMinutes(10);

    public static final Duration ALBUM_TTL = Duration.ofMinutes(10);

    public static final Duration SONG_TTL = Duration.ofMinutes(10);

    public static final Duration SEARCH_TTL = Duration.ofMinutes(2);

}