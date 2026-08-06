package com.jeeva.musicstreaming.cache.pubsub;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheInvalidationPublisher {

    public static final String CHANNEL = "cache:invalidate";

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public void publish(CacheInvalidationEvent event) {

        try {

            redisTemplate.convertAndSend(
                    CHANNEL,
                    objectMapper.writeValueAsString(event)
            );

            log.info(
                    "Published cache invalidation. key={}",
                    event.cacheKey()
            );

        } catch (Exception exception) {

            log.error(
                    "Failed to publish cache invalidation.",
                    exception
            );
        }
    }
}