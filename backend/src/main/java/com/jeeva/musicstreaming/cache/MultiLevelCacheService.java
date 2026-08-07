package com.jeeva.musicstreaming.cache;

import com.jeeva.musicstreaming.cache.caffeine.LocalCacheService;
import com.jeeva.musicstreaming.cache.redis.RedisCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;

@Slf4j
@Service
@Primary
@RequiredArgsConstructor
public class MultiLevelCacheService implements CacheService {

    private final LocalCacheService localCache;
    private final RedisCacheService redisCache;


    @Override
    public <T> Optional<T> get(
            String key,
            Class<T> type
    ) {

        Optional<T> local =
                localCache.get(key, type);

        if (local.isPresent()) {

            log.debug(
                    "Caffeine hit. key={}",
                    key
            );

            return local;
        }

        log.debug(
                "Caffeine miss. key={}",
                key
        );

        Optional<T> redis =
                redisCache.get(key, type);

        redis.ifPresent(value ->
                localCache.put(key, value));

        return redis;
    }

    @Override
    public void put(
            String key,
            Object value,
            Duration ttl
    ) {

        redisCache.put(
                key,
                value,
                ttl
        );

        localCache.put(
                key,
                value
        );
    }

    @Override
    public void evict(String key) {

        redisCache.evict(key);

        localCache.evict(key);
    }

    @Override
    public Duration getRemainingTtl(String key) {

        return redisCache.getRemainingTtl(key);
    }


    @Override
    public <T> T getOrLoad(
            String key,
            Class<T> type,
            Duration ttl,
            Supplier<T> loader
    ) {

        Optional<T> local = localCache.get(key, type);

        if (local.isPresent()) {
            return local.get();
        }

        T value = redisCache.getOrLoad(
                key,
                type,
                ttl,
                loader
        );

        localCache.put(
                key,
                value
        );

        return value;
    }

    @Override
    public <T> T refreshAhead(
            String key,
            Class<T> type,
            Duration ttl,
            Duration refreshThreshold,
            Supplier<T> loader
    ) {

        return redisCache.refreshAhead(
                key,
                type,
                ttl,
                refreshThreshold,
                loader
        );
    }
}