package com.jeeva.musicstreaming.kafka.config;

import com.jeeva.musicstreaming.event.SongPlayedEvent;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.config.SslConfigs;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfiguration {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.properties.security.protocol}")
    private String securityProtocol;

    @Value("${spring.kafka.properties.sasl.mechanism}")
    private String saslMechanism;

    @Value("${spring.kafka.properties.sasl.jaas.config}")
    private String saslJaasConfig;

    @Value("${spring.kafka.properties.ssl.truststore.type}")
    private String truststoreType;

    @Value("${spring.kafka.properties.ssl.truststore.location}")
    private String truststoreLocation;


    @Bean
    public ProducerFactory<String, SongPlayedEvent> producerFactory() {

        Map<String, Object> config = new HashMap<>();

        // Kafka connection
        config.put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
        );

        // Serializers
        config.put(
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class
        );

        config.put(
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                JsonSerializer.class
        );

        // Aiven SASL authentication
        config.put(
                CommonClientConfigs.SECURITY_PROTOCOL_CONFIG,
                securityProtocol
        );

        config.put(
                SaslConfigs.SASL_MECHANISM,
                saslMechanism
        );

        config.put(
                SaslConfigs.SASL_JAAS_CONFIG,
                saslJaasConfig
        );

        // Aiven TLS
        config.put(
                SslConfigs.SSL_TRUSTSTORE_TYPE_CONFIG,
                truststoreType
        );

        config.put(
                SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG,
                truststoreLocation
        );

        return new DefaultKafkaProducerFactory<>(config);
    }


    @Bean
    public KafkaTemplate<String, SongPlayedEvent> kafkaTemplate() {

        return new KafkaTemplate<>(producerFactory());
    }


    @Bean
    public NewTopic songPlayedTopic() {

        return TopicBuilder
                .name("song-played")
                .partitions(2)
                .replicas(1)
                .build();
    }
}