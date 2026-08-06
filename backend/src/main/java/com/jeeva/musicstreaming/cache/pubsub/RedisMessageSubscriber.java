package com.jeeva.musicstreaming.cache.pubsub;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;

@Slf4j
@RequiredArgsConstructor
public class RedisMessageSubscriber
        implements MessageListener {

    private final ObjectMapper objectMapper;
    private final CacheInvalidationSubscriber subscriber;

    @Override
    public void onMessage(
            Message message,
            byte[] pattern
    ) {

        try {

            CacheInvalidationEvent event =
                    objectMapper.readValue(
                            message.getBody(),
                            CacheInvalidationEvent.class
                    );

            subscriber.invalidate(event);

        } catch (Exception exception) {

            log.error(
                    "Failed to process cache invalidation message.",
                    exception
            );
        }
    }
}