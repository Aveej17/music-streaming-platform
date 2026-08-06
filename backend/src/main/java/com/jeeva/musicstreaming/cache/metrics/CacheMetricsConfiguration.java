package com.jeeva.musicstreaming.cache.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
public class CacheMetricsConfiguration {

    private final MeterRegistry registry;

    public CacheMetricsConfiguration(MeterRegistry registry) {
        this.registry = registry;
    }

    @PostConstruct
    void configure() {

        registry.config()
                .commonTags(
                        "application", "music-streaming-platform",
                        "cache", "redis"
                );
    }
}