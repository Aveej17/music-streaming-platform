package com.jeeva.musicstreaming.catalog.exception;

import java.util.UUID;

public class AlbumCannotBePublishedException extends RuntimeException {

    public AlbumCannotBePublishedException(UUID albumId) {
        super("Album has no songs to publish : " + albumId);
    }
}