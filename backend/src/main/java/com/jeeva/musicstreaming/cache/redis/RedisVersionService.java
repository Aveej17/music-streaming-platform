package com.jeeva.musicstreaming.cache.redis;

import com.jeeva.musicstreaming.cache.VersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RedisVersionService implements VersionService {

    private static final String ARTIST_VERSION = "artist:version:";

    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public long getArtistVersion(UUID artistId) {

        String key = ARTIST_VERSION + artistId;

        String version = redisTemplate.opsForValue().get(key);

        if (version != null) {
            return Long.parseLong(version);
        }

        Boolean created =
                redisTemplate.opsForValue()
                        .setIfAbsent(key, "1");

        if (Boolean.TRUE.equals(created)) {
            return 1L;
        }

        return Long.parseLong(
                redisTemplate.opsForValue().get(key)
        );
    }

    @Override
    public void incrementArtistVersion(UUID artistId) {

        redisTemplate
                .opsForValue()
                .increment(ARTIST_VERSION + artistId);
    }

}