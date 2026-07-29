package com.jeeva.musicstreaming.identity.dto;

import java.util.UUID;

public record RegisterUserResponse(

        UUID id,
        String displayName,
        String email

) {}