package com.jeeva.musicstreaming.cache;

import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;

public interface CacheService {

    <T> Optional<T> get(
            String key,
            Class<T> type
    );

    void put(
            String key,
            Object value,
            Duration ttl
    );

    void evict(
            String key
    );

    <T> T getOrLoad(
            String key,
            Class<T> type,
            Duration ttl,
            Supplier<T> loader
    );

    Duration getRemainingTtl(String key);

    public <T> T refreshAhead(
            String key,
            Class<T> type,
            Duration ttl,
            Duration refreshThreshold,
            Supplier<T> loader
    );

}
