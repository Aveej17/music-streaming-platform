package com.jeeva.musicstreaming.kafka.producer;

import com.jeeva.musicstreaming.event.SongPlayedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SongPlayedEventPublisher {

    private static final String TOPIC = "song-played";

    private final KafkaTemplate<String, SongPlayedEvent> kafkaTemplate;

    private final ThreadPoolTaskExecutor kafkaEventExecutor;

    public void publish(SongPlayedEvent event) {

        try {

            kafkaEventExecutor.execute(
                    () -> publishToKafka(event)
            );

            log.debug(
                    "SongPlayedEvent queued. songId={}",
                    event.songId()
            );

        } catch (TaskRejectedException ex) {

            /*
             * Queue is full.
             *
             * Do NOT block the HTTP request.
             * Analytics is non-critical for playback.
             */
            log.warn(
                    "SongPlayedEvent dropped because publisher queue is full. songId={}",
                    event.songId()
            );
        }
    }

    private void publishToKafka(SongPlayedEvent event) {

        log.debug(
                "Publishing SongPlayedEvent. topic={}, songId={}",
                TOPIC,
                event.songId()
        );

        try {

            kafkaTemplate
                    .send(
                            TOPIC,
                            event.songId().toString(),
                            event
                    )
                    .whenComplete((result, ex) -> {

                        if (ex != null) {

                            log.error(
                                    "Failed to publish SongPlayedEvent. songId={}",
                                    event.songId(),
                                    ex
                            );

                            return;
                        }

                        log.info(
                                "SongPlayedEvent published successfully. " +
                                        "songId={}, partition={}, offset={}",
                                event.songId(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset()
                        );
                    });

        } catch (Exception ex) {

            /*
             * Handles failures that happen before KafkaTemplate
             * can even establish the asynchronous send.
             *
             * Most importantly: this happens on the Kafka event
             * worker, NOT the HTTP request thread.
             */
            log.error(
                    "Kafka publish failed before send. songId={}",
                    event.songId(),
                    ex
            );
        }
    }
}