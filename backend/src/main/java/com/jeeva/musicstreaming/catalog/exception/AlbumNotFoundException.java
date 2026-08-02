package com.jeeva.musicstreaming.catalog.exception;

import java.util.UUID;

public class AlbumNotFoundException extends RuntimeException {

    public AlbumNotFoundException(UUID albumId) {
        super("Album not found: " + albumId);
    }
}