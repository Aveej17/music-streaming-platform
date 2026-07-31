package com.jeeva.musicstreaming.catalog.dto;

import com.jeeva.musicstreaming.catalog.domain.enums.ArtistRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record CreateArtistRequest(

        @NotBlank
        String name,

        @NotEmpty
        Set<ArtistRole> roles

) {
}