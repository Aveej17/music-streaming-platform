package com.jeeva.musicstreaming.cache;

import java.time.Duration;

public final class CacheConstants {

    private CacheConstants() {
    }

    public static final Duration ARTIST_DETAILS_TTL = Duration.ofMinutes(10);

    public static final Duration ALBUM_DETAILS_TTL = Duration.ofMinutes(10);

    public static final Duration SONG_DETAILS_TTL = Duration.ofMinutes(10);

    public static final Duration SEARCH_TTL = Duration.ofMinutes(2);

    public static final Duration BROWSE_TTL = Duration.ofMinutes(2);

}