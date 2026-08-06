package com.jeeva.musicstreaming.cache.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class CacheMetrics {

    // Redis
    private final Counter redisHits;
    private final Counter redisMisses;
    private final Counter redisPuts;
    private final Counter redisEvictions;

    // Local (Caffeine)
    private final Counter localHits;
    private final Counter localMisses;
    private final Counter localPuts;
    private final Counter localEvictions;

    // DB Loader
    private final Counter loads;
    private final Timer loadTimer;

    public CacheMetrics(MeterRegistry registry) {

        redisHits = Counter.builder("cache.redis.hit")
                .description("Redis cache hits")
                .register(registry);

        redisMisses = Counter.builder("cache.redis.miss")
                .description("Redis cache misses")
                .register(registry);

        redisPuts = Counter.builder("cache.redis.put")
                .description("Redis cache puts")
                .register(registry);

        redisEvictions = Counter.builder("cache.redis.evict")
                .description("Redis cache evictions")
                .register(registry);

        localHits = Counter.builder("cache.local.hit")
                .description("Local cache hits")
                .register(registry);

        localMisses = Counter.builder("cache.local.miss")
                .description("Local cache misses")
                .register(registry);

        localPuts = Counter.builder("cache.local.put")
                .description("Local cache puts")
                .register(registry);

        localEvictions = Counter.builder("cache.local.evict")
                .description("Local cache evictions")
                .register(registry);

        loads = Counter.builder("cache.load")
                .description("Database loads")
                .register(registry);

        loadTimer = Timer.builder("cache.load.duration")
                .description("Database load duration")
                .register(registry);
    }

    public void redisHit() {
        redisHits.increment();
    }

    public void redisMiss() {
        redisMisses.increment();
    }

    public void redisPut() {
        redisPuts.increment();
    }

    public void redisEvict() {
        redisEvictions.increment();
    }

    public void localHit() {
        localHits.increment();
    }

    public void localMiss() {
        localMisses.increment();
    }

    public void localPut() {
        localPuts.increment();
    }

    public void localEvict() {
        localEvictions.increment();
    }

    public void load() {
        loads.increment();
    }

    public void recordLoadTime(long durationNanos) {
        loadTimer.record(durationNanos, TimeUnit.NANOSECONDS);
    }
}