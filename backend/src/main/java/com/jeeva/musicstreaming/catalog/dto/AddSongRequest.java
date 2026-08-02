package com.jeeva.musicstreaming.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public record AddSongRequest(

        @NotBlank
        String title,

        @NotNull
        Integer durationInSeconds,

        @NotEmpty
        List<UUID> artistIds,

        @NotNull
        MultipartFile file

) {
}