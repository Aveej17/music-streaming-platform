package com.jeeva.musicstreaming.cache.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisConnectionLogger {

    private final RedisTemplate<String, String> redisTemplate;

    private final RedisProperties redisProperties;

    @PostConstruct
    public void logConnection() {

        log.info("Connecting to Redis...");
        log.info("Host={}", redisProperties.getHost());
        log.info("Port={}", redisProperties.getPort());

        try {

            redisTemplate.getConnectionFactory()
                    .getConnection()
                    .ping();

            log.info("Redis connection established successfully.");

        } catch (Exception exception) {

            log.error("Failed to connect to Redis.", exception);

        }

    }

}