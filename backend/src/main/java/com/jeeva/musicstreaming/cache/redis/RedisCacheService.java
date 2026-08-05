package com.jeeva.musicstreaming.cache.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeeva.musicstreaming.cache.CacheException;
import com.jeeva.musicstreaming.cache.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisCacheService implements CacheService {

    private final RedisTemplate<String, String> redisTemplate;

    private final ObjectMapper objectMapper;

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {

        try {

            String value = redisTemplate.opsForValue().get(key);

            if (value == null) {
                log.debug("Cache miss. key={}", key);
                return Optional.empty();
            }
            log.debug("Cache hit. key={}", key);
            return Optional.of(
                    objectMapper.readValue(value, type)
            );

        } catch (Exception exception) {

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
            log.debug("Cache put. key={}", key);

        } catch (JsonProcessingException exception) {

            throw new CacheException(
                    "Failed to serialize cache value.",
                    exception
            );

        } catch (Exception exception) {

            log.error("Redis PUT failed. key={}", key, exception);
        }
    }

    @Override
    public void evict(String key) {

        try {

            redisTemplate.delete(key);
            log.debug("Cache evicted. key={}", key);

        } catch (Exception exception) {

            log.error("Redis DELETE failed. key={}", key, exception);
        }

    }

}