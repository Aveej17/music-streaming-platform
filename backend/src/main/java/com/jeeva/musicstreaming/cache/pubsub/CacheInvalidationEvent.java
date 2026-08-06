package com.jeeva.musicstreaming.cache.pubsub;

public record CacheInvalidationEvent(
        String cacheKey
) {
}
