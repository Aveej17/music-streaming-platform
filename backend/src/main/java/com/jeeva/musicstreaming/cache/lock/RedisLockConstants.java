package com.jeeva.musicstreaming.cache.lock;

import java.time.Duration;

public final class RedisLockConstants {

    public static final String LOCK_PREFIX = "lock:";

    public static final Duration LOCK_TTL = Duration.ofSeconds(5);

    public static final Duration INITIAL_RETRY_DELAY = Duration.ofMillis(20);

    public static final Duration MAX_RETRY_DELAY = Duration.ofMillis(500);

    public static final Duration ACQUIRE_TIMEOUT = Duration.ofSeconds(2);

    public static final int MAX_RETRIES = 10;

    private RedisLockConstants() {
    }
}