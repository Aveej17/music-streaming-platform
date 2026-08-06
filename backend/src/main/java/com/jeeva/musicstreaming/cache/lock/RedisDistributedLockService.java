package com.jeeva.musicstreaming.cache.lock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisDistributedLockService
        implements DistributedLockService {

    private final StringRedisTemplate redisTemplate;

    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT =
            new DefaultRedisScript<>(
                    """
                    if redis.call('GET', KEYS[1]) == ARGV[1] then
                        return redis.call('DEL', KEYS[1])
                    end
                    return 0
                    """,
                    Long.class
            );

    @Override
    public String tryLock(String key) {

        String lockKey =
                RedisLockConstants.LOCK_PREFIX + key;

        String lockId =
                UUID.randomUUID().toString();

        Boolean acquired =
                redisTemplate.opsForValue()
                        .setIfAbsent(
                                lockKey,
                                lockId,
                                RedisLockConstants.LOCK_TTL
                        );

        if (Boolean.TRUE.equals(acquired)) {

            log.debug("Distributed lock acquired. key={}", lockKey);

            return lockId;
        }

        return null;
    }

    @Override
    public void unlock(
            String key,
            String lockId
    ) {

        String lockKey =
                RedisLockConstants.LOCK_PREFIX + key;

        redisTemplate.execute(
                UNLOCK_SCRIPT,
                Collections.singletonList(lockKey),
                lockId
        );

        log.debug("Distributed lock released. key={}", lockKey);
    }
}