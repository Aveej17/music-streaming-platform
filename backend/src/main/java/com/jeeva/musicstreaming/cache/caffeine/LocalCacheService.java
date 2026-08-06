package com.jeeva.musicstreaming.cache.caffeine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.jeeva.musicstreaming.cache.CacheException;
import com.jeeva.musicstreaming.cache.metrics.CacheMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocalCacheService {

    private final Cache<String, String> cache;
    private final ObjectMapper objectMapper;
    private final CacheMetrics cacheMetrics;

    public <T> Optional<T> get(
            String key,
            Class<T> type
    ) {

        try {

            String json = cache.getIfPresent(key);

            if (json == null) {

                cacheMetrics.localMiss();

                log.debug("Local cache miss. key={}", key);

                return Optional.empty();
            }

            cacheMetrics.localHit();

            log.debug("Local cache hit. key={}", key);

            return Optional.of(
                    objectMapper.readValue(json, type)
            );

        } catch (Exception exception) {

            throw new CacheException(
                    "Failed to read local cache.",
                    exception
            );
        }
    }

    public void put(
            String key,
            Object value
    ) {

        try {

            cache.put(
                    key,
                    objectMapper.writeValueAsString(value)
            );

            cacheMetrics.localPut();

            log.debug("Local cache put. key={}", key);

        } catch (Exception exception) {

            throw new CacheException(
                    "Failed to write local cache.",
                    exception
            );
        }
    }

    public void evict(String key) {

        cache.invalidate(key);

        cacheMetrics.localEvict();

        log.debug("Local cache evicted. key={}", key);
    }
}