package com.jeeva.musicstreaming.cache.pubsub;

import com.jeeva.musicstreaming.cache.caffeine.LocalCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheInvalidationSubscriber {

    private final LocalCacheService localCacheService;

    public void invalidate(CacheInvalidationEvent event) {

        log.info(
                "Invalidating local cache. key={}",
                event.cacheKey()
        );

        localCacheService.evict(
                event.cacheKey()
        );
    }
}