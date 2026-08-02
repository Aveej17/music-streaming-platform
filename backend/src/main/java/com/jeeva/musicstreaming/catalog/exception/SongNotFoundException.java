package com.jeeva.musicstreaming.catalog.exception;

import java.util.UUID;

public class SongNotFoundException extends RuntimeException {

    public SongNotFoundException(UUID artistId) {
        super("Song not found: " + artistId);
    }
}