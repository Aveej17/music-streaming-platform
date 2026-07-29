package com.jeeva.musicstreaming.identity.dto;

public record RegisterUserRequest(

        String displayName,
        String email,
        String password

) {}