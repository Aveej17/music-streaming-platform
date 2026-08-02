package com.jeeva.musicstreaming.common.validation;

import java.util.Set;

public final class AllowedSortFields {

    public static final Set<String> ARTIST =
            Set.of("name");

    public static final Set<String> ALBUM =
            Set.of("name", "status");

    public static final Set<String> SONG =
            Set.of("title", "durationInSeconds");

    private AllowedSortFields() {
    }
}