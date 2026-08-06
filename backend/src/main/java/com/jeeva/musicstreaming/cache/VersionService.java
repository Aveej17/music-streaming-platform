package com.jeeva.musicstreaming.cache;

import java.util.UUID;

public interface VersionService {

    long getArtistVersion(UUID artistId);

    void incrementArtistVersion(UUID artistId);
}