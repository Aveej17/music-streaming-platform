package com.jeeva.musicstreaming.storage.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;


@Slf4j
@Configuration
@RequiredArgsConstructor
public class StorageConfiguration {

    private final StorageProperties properties;

    @Bean
    public S3Client s3Client() {

        log.info("Initializing Cloudflare R2 S3Client");
        log.info("Endpoint      : {}", properties.getEndpoint());
        log.info("Bucket        : {}", properties.getBucket());
        log.info("Account Id    : {}", properties.getAccountId());
        log.info("Access Key Id : {}****",
                properties.getAccessKey().substring(0, 4));

        AwsBasicCredentials credentials =
                AwsBasicCredentials.create(
                        properties.getAccessKey(),
                        properties.getSecretKey()
                );

        S3Client client = S3Client.builder()
                .endpointOverride(URI.create(properties.getEndpoint()))
                .credentialsProvider(
                        StaticCredentialsProvider.create(credentials)
                )
                .region(Region.US_EAST_1)
                .serviceConfiguration(
                        S3Configuration.builder()
                                .pathStyleAccessEnabled(true)
                                .build()
                )
                .build();

        log.info("Cloudflare R2 S3Client initialized successfully.");

        return client;
    }


    @Bean
    public S3Presigner s3Presigner() {

        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                properties.getAccessKey(),
                properties.getSecretKey()
        );

        return S3Presigner.builder()
                .credentialsProvider(
                        StaticCredentialsProvider.create(credentials)
                )
                .endpointOverride(
                        URI.create(properties.getEndpoint())
                )
                .region(Region.US_EAST_1)
                .build();
    }
}