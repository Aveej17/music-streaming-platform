package com.jeeva.musicstreaming.storage.dto;

public record UploadResult(

        String objectKey,

        String originalFileName,

        Long size,

        String contentType

) {
}