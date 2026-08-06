package com.jeeva.musicstreaming.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class CacheConfiguration {

    @Bean(destroyMethod = "shutdown")
    public ExecutorService cacheRefreshExecutor() {

        return Executors.newFixedThreadPool(
                4,
                Thread.ofPlatform()
                        .name("cache-refresh-", 0)
                        .factory()
        );
    }

    @Bean
    public Cache<String, String> caffeineCache() {

        return Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(Duration.ofMinutes(30))
                .build();
    }
}