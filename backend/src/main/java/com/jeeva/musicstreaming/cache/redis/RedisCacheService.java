package com.jeeva.musicstreaming.cache.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeeva.musicstreaming.cache.CacheException;
import com.jeeva.musicstreaming.cache.CacheService;
import com.jeeva.musicstreaming.cache.lock.DistributedLockService;
import com.jeeva.musicstreaming.cache.lock.RedisLockConstants;
import com.jeeva.musicstreaming.cache.metrics.CacheMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisCacheService implements CacheService {

    private final RedisTemplate<String, String> redisTemplate;
    private final DistributedLockService lockService;
    private final ExecutorService executor;
    private final ObjectMapper objectMapper;
    private final CacheMetrics cacheMetrics;

    private final Set<String> refreshing =
            ConcurrentHashMap.newKeySet();

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {

        try {

            String value = redisTemplate.opsForValue().get(key);

            if (value == null) {

                cacheMetrics.redisMiss();

                log.debug("Cache miss. key={}", key);

                return Optional.empty();
            }

            cacheMetrics.redisHit();

            log.debug("Cache hit. key={}", key);

            return Optional.of(
                    objectMapper.readValue(value, type)
            );

        } catch (Exception exception) {

            cacheMetrics.redisMiss();

            log.error(
                    "Redis unavailable. Falling back to database. key={}",
                    key,
                    exception
            );

            return Optional.empty();
        }
    }

    @Override
    public void put(
            String key,
            Object value,
            Duration ttl
    ) {

        try {

            String json = objectMapper.writeValueAsString(value);

            redisTemplate
                    .opsForValue()
                    .set(key, json, ttl);

            cacheMetrics.redisPut();

            log.debug("Cache put. key={}", key);

        } catch (JsonProcessingException exception) {

            throw new CacheException(
                    "Failed to serialize cache value.",
                    exception
            );

        } catch (Exception exception) {

            log.error(
                    "Redis PUT failed. key={}",
                    key,
                    exception
            );
        }
    }

    @Override
    public void evict(String key) {

        try {

            redisTemplate.delete(key);

            cacheMetrics.redisEvict();

            log.debug("Cache evicted. key={}", key);

        } catch (Exception exception) {

            log.error(
                    "Redis DELETE failed. key={}",
                    key,
                    exception
            );
        }
    }

    @Override
    public Duration getRemainingTtl(String key) {

        Long seconds = redisTemplate.getExpire(
                key,
                TimeUnit.SECONDS
        );

        if (seconds == null || seconds < 0) {
            return Duration.ZERO;
        }

        return Duration.ofSeconds(seconds);
    }

    @Override
    public <T> T getOrLoad(
            String key,
            Class<T> type,
            Duration ttl,
            Supplier<T> loader
    ) {

        log.debug("Cache lookup. key={}", key);

        Optional<T> cached = get(key, type);

        if (cached.isPresent()) {

            log.debug(
                    "Returning cached value. key={}",
                    key
            );

            return cached.get();
        }

        log.info(
                "Cache miss. Loading value. key={}",
                key
        );

        return loadWithDistributedLock(
                key,
                type,
                ttl,
                loader
        );
    }

    @Override
    public <T> T refreshAhead(
            String key,
            Class<T> type,
            Duration ttl,
            Duration refreshThreshold,
            Supplier<T> loader
    ) {

        Optional<T> cached = get(key, type);

        if (cached.isEmpty()) {

            log.info(
                    "Cache miss. Loading value. key={}",
                    key
            );

            return loadWithDistributedLock(
                    key,
                    type,
                    ttl,
                    loader
            );
        }

        Duration remaining = getRemainingTtl(key);

        log.debug(
                "Cache hit. Remaining TTL={}s. key={}",
                remaining.toSeconds(),
                key
        );

        if (remaining.compareTo(refreshThreshold) <= 0) {

            log.info(
                    "Scheduling refresh-ahead. remainingTtl={}s key={}",
                    remaining.toSeconds(),
                    key
            );

            scheduleRefresh(
                    key,
                    type,
                    ttl,
                    loader
            );
        }

        return cached.get();
    }

    private <T> void scheduleRefresh(
            String key,
            Class<T> type,
            Duration ttl,
            Supplier<T> loader
    ) {

        if (!refreshing.add(key)) {

            log.debug(
                    "Refresh already scheduled. key={}",
                    key
            );

            return;
        }

        log.debug(
                "Submitting refresh task. key={}",
                key
        );

        executor.execute(() -> {

            try {

                log.info(
                        "Refresh started. key={}",
                        key
                );

                loadWithDistributedLock(
                        key,
                        type,
                        ttl,
                        loader
                );

                log.info(
                        "Refresh completed. key={}",
                        key
                );

            } catch (Exception exception) {

                log.error(
                        "Refresh failed. key={}",
                        key,
                        exception
                );

            } finally {

                refreshing.remove(key);

                log.debug(
                        "Refresh marker cleared. key={}",
                        key
                );
            }
        });
    }

    private <T> T loadWithDistributedLock(
            String key,
            Class<T> type,
            Duration ttl,
            Supplier<T> loader
    ) {

        log.debug(
                "Attempting distributed lock. key={}",
                key
        );

        long deadline =
                System.nanoTime() +
                        RedisLockConstants.ACQUIRE_TIMEOUT.toNanos();

        Duration retryDelay =
                RedisLockConstants.INITIAL_RETRY_DELAY;

        while (System.nanoTime() < deadline) {

            String lockId = lockService.tryLock(key);

            if (lockId != null) {

                log.debug(
                        "Distributed lock acquired. key={}",
                        key
                );

                try {

                    Optional<T> cached = get(key, type);

                    if (cached.isPresent()) {

                        log.debug(
                                "Cache populated while waiting for lock. key={}",
                                key
                        );

                        return cached.get();
                    }

                    log.info(
                            "Loading value from source. key={}",
                            key
                    );

                    long start = System.nanoTime();

                    T value = loader.get();

                    cacheMetrics.load();

                    cacheMetrics.recordLoadTime(
                            System.nanoTime() - start
                    );

                    put(
                            key,
                            value,
                            ttl
                    );

                    log.info(
                            "Cached freshly loaded value. key={}",
                            key
                    );

                    return value;

                } finally {

                    lockService.unlock(
                            key,
                            lockId
                    );

                    log.debug(
                            "Distributed lock released. key={}",
                            key
                    );
                }
            }

            try {

                log.debug(
                        "Distributed lock busy. Retrying in {} ms. key={}",
                        retryDelay.toMillis(),
                        key
                );

                Thread.sleep(retryDelay.toMillis());

            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

                log.warn(
                        "Interrupted while waiting for distributed lock. key={}",
                        key,
                        exception
                );

                throw new CacheException(
                        "Interrupted while waiting for distributed lock.",
                        exception
                );
            }

            retryDelay = retryDelay.multipliedBy(2);

            if (retryDelay.compareTo(
                    RedisLockConstants.MAX_RETRY_DELAY) > 0) {

                retryDelay =
                        RedisLockConstants.MAX_RETRY_DELAY;
            }
        }

        log.warn(
                "Failed to acquire distributed lock within timeout. Falling back to loader. key={}",
                key
        );

        return loader.get();
    }
}