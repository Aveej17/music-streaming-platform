package com.jeeva.musicstreaming.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record CreateAlbumRequest(

        @NotBlank
        String name,

        @NotEmpty
        List<UUID> artistIds

) {
}