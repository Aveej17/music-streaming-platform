package com.jeeva.musicstreaming.catalog.exception;

import java.util.UUID;

public class ArtistNotFoundException extends RuntimeException {

    public ArtistNotFoundException(UUID artistId) {
        super("Artist not found: " + artistId);
    }
}