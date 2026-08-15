package com.jeeva.musicstreaming.kafka.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class KafkaEventExecutorConfiguration {

    @Bean(name = "kafkaEventExecutor")
    public ThreadPoolTaskExecutor kafkaEventExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);

        // Important: bounded queue.
        executor.setQueueCapacity(1000);

        executor.setThreadNamePrefix("kafka-event-");

        /*
         * NEVER run the task on the HTTP request thread.
         *
         * If Kafka is down and the queue is full,
         * reject the event instead of blocking the request.
         */
        executor.setRejectedExecutionHandler(
                new ThreadPoolExecutor.AbortPolicy()
        );

        executor.initialize();

        return executor;
    }
}