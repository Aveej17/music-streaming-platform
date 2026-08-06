package com.jeeva.musicstreaming.cache;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CacheKeyGenerator {


    private final VersionService versionService;

    private static final String ARTIST_DETAILS = "artist:details:";
    private static final String ALBUM_DETAILS = "album:details:";
    private static final String SONG_DETAILS = "song:details:";

    private static final String SEARCH = "catalog:search:";

    private static final String BROWSE_ARTISTS = "catalog:browse:artists:";
    private static final String BROWSE_ALBUMS = "catalog:browse:albums:";
    private static final String BROWSE_SONGS = "catalog:browse:songs:";

    public CacheKeyGenerator(VersionService versionService) {
        this.versionService = versionService;
    }

    public String artistDetails(UUID artistId) {

        long version =
                versionService.getArtistVersion(artistId);

        return "artist:"
                + artistId
                + ":v"
                + version
                + ":details";
    }

    public String albumDetails(UUID albumId) {
        return ALBUM_DETAILS + albumId;
    }

    public String songDetails(UUID songId) {
        return SONG_DETAILS + songId;
    }

    public String search(String query) {
        return SEARCH + normalize(query);
    }

    public String browseArtists(Pageable pageable) {
        return BROWSE_ARTISTS + pageable(pageable);
    }

    public String browseAlbums(Pageable pageable) {
        return BROWSE_ALBUMS + pageable(pageable);
    }

    public String browseSongs(Pageable pageable) {
        return BROWSE_SONGS + pageable(pageable);
    }

    private String normalize(String query) {
        return query.trim().toLowerCase();
    }

    private String pageable(Pageable pageable) {

        return pageable.getPageNumber()
                + ":"
                + pageable.getPageSize()
                + ":"
                + pageable.getSort();

    }

}