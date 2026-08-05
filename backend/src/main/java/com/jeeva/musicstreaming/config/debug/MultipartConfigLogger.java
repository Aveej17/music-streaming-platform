package com.jeeva.musicstreaming.config.debug;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.web.servlet.MultipartProperties;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MultipartConfigLogger {

    private final MultipartProperties multipartProperties;

    @PostConstruct
    void log() {

        log.info("Max file size={}", multipartProperties.getMaxFileSize());
        log.info("Max request size={}", multipartProperties.getMaxRequestSize());

    }
}