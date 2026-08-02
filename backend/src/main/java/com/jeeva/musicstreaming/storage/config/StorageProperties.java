package com.jeeva.musicstreaming.storage.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "storage.r2")
@Getter
@Setter
public class StorageProperties {

    private String accountId;

    private String accessKey;

    private String secretKey;

    private String bucket;

    private String endpoint;
}