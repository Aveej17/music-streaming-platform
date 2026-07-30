package com.jeeva.musicstreaming.common.exception;

import com.jeeva.musicstreaming.common.exception.enums.ErrorCode;

import java.time.Instant;

public record ApiError(
        Instant timestamp,
        int status,
        ErrorCode errorCode,
        String message,
        String path
) {
}