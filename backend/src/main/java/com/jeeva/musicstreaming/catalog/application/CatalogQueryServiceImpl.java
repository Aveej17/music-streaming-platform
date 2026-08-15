package com.jeeva.musicstreaming.catalog.application;

import com.jeeva.musicstreaming.cache.CacheConstants;
import com.jeeva.musicstreaming.cache.CacheKeyGenerator;
import com.jeeva.musicstreaming.cache.CacheService;
import com.jeeva.musicstreaming.catalog.application.services.CatalogQueryService;
import com.jeeva.musicstreaming.catalog.domain.model.Album;
import com.jeeva.musicstreaming.catalog.domain.model.Artist;
import com.jeeva.musicstreaming.catalog.domain.model.Song;
import com.jeeva.musicstreaming.catalog.domain.repository.AlbumRepository;
import com.jeeva.musicstreaming.catalog.domain.repository.ArtistRepository;
import com.jeeva.musicstreaming.catalog.domain.repository.SongRepository;
import com.jeeva.musicstreaming.catalog.dto.details.*;
import com.jeeva.musicstreaming.catalog.dto.search.*;
import com.jeeva.musicstreaming.catalog.dto.summary.AlbumArtistResponse;
import com.jeeva.musicstreaming.catalog.dto.summary.AlbumSummaryResponse;
import com.jeeva.musicstreaming.catalog.dto.summary.ArtistSummaryResponse;
import com.jeeva.musicstreaming.catalog.dto.summary.SongSummaryResponse;
import com.jeeva.musicstreaming.catalog.exception.AlbumNotFoundException;
import com.jeeva.musicstreaming.catalog.exception.ArtistNotFoundException;
import com.jeeva.musicstreaming.catalog.exception.SongNotFoundException;
import com.jeeva.musicstreaming.common.validation.AllowedSortFields;
import com.jeeva.musicstreaming.common.validation.PageableValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogQueryServiceImpl
        implements CatalogQueryService {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final SongRepository songRepository;
    private final CacheService cacheService;
    private final CacheKeyGenerator cacheKeyGenerator;

    @Override
    public SearchResponse search(String query) {

        log.info("Searching catalog. query={}", query);

        String cacheKey = cacheKeyGenerator.search(query);

        return cacheService.getOrLoad(
                cacheKey,
                SearchResponse.class,
                CacheConstants.SEARCH_TTL,
                () -> {

                    List<ArtistSearchResponse> artists = artistRepository
                            .searchByName(query)
                            .stream()
                            .map(artist -> new ArtistSearchResponse(
                                    artist.getArtistId(),
                                    artist.getName()
                            ))
                            .toList();

                    List<AlbumSearchResponse> albums = albumRepository
                            .searchPublishedByName(query)
                            .stream()
                            .map(album -> new AlbumSearchResponse(
                                    album.getAlbumId(),
                                    album.getName(),
                                    album.getArtistIds()
                            ))
                            .toList();

                    List<SongSearchResponse> songs = songRepository
                            .searchPublishedByTitle(query)
                            .stream()
                            .map(song -> new SongSearchResponse(
                                    song.getSongId(),
                                    song.getTitle(),
                                    song.getDurationInSeconds(),
                                    song.getAlbumId()
                            ))
                            .toList();

                    return new SearchResponse(
                            artists,
                            albums,
                            songs
                    );
                }
        );
    }

    @Override
    @SuppressWarnings("unchecked")
    public Page<ArtistSummaryResponse> browseArtists(Pageable pageable) {

        PageableValidator.validateSortFields(
                pageable,
                AllowedSortFields.ARTIST
        );

        log.info("Browse artists requested.");

        String cacheKey = cacheKeyGenerator.browseArtists(pageable);

        Optional<?> cached = cacheService.get(cacheKey, Page.class);

        if (cached.isPresent()) {
            log.info("Returning artists page from cache.");
            return (Page<ArtistSummaryResponse>) cached.get();
        }

        log.info("Cache miss. Loading artists page from database.");

        Page<ArtistSummaryResponse> response =
                artistRepository
                        .findAll(pageable)
                        .map(artist -> new ArtistSummaryResponse(
                                artist.getArtistId(),
                                artist.getName(),
                                artist.getRoles()
                        ));

        cacheService.put(
                cacheKey,
                response,
                CacheConstants.BROWSE_ARTISTS_TTL
        );

        return response;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Page<AlbumSummaryResponse> browseAlbums(Pageable pageable) {

        PageableValidator.validateSortFields(
                pageable,
                AllowedSortFields.ALBUM
        );

        log.info("Browse albums requested.");

        String cacheKey = cacheKeyGenerator.browseAlbums(pageable);

        Optional<?> cached = cacheService.get(cacheKey, Page.class);

        if (cached.isPresent()) {
            log.info("Returning albums page from cache.");
            return (Page<AlbumSummaryResponse>) cached.get();
        }

        log.info("Cache miss. Loading albums page from database.");

        Page<AlbumSummaryResponse> response =
                albumRepository
                        .findVisibleAlbums(pageable)
                        .map(album -> new AlbumSummaryResponse(
                                album.getAlbumId(),
                                album.getName(),
                                album.getStatus(),
                                album.getArtistIds(),
                                album.getSongIds().size()
                        ));

        cacheService.put(
                cacheKey,
                response,
                CacheConstants.BROWSE_ALBUMS_TTL
        );

        return response;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Page<SongSummaryResponse> browseSongs(Pageable pageable) {

        PageableValidator.validateSortFields(
                pageable,
                AllowedSortFields.SONG
        );

        log.info("Browse songs requested.");

        String cacheKey = cacheKeyGenerator.browseSongs(pageable);

        Optional<?> cached = cacheService.get(cacheKey, Page.class);

        if (cached.isPresent()) {
            log.info("Returning songs page from cache.");
            return (Page<SongSummaryResponse>) cached.get();
        }

        log.info("Cache miss. Loading songs page from database.");

        Page<SongSummaryResponse> response =
                songRepository
                        .findVisibleSongs(pageable)
                        .map(song -> new SongSummaryResponse(
                                song.getSongId(),
                                song.getTitle(),
                                song.getDurationInSeconds(),
                                song.getAlbumId(),
                                song.getArtistIds()
                        ));

        cacheService.put(
                cacheKey,
                response,
                CacheConstants.BROWSE_SONGS_TTL
        );

        return response;
    }

    @Override
    public ArtistDetailsResponse getArtist(UUID artistId) {

        log.info("Artist details requested. artistId={}", artistId);

        String cacheKey = cacheKeyGenerator.artistDetails(artistId);

        return cacheService.getOrLoad(
                cacheKey,
                ArtistDetailsResponse.class,
                CacheConstants.ARTIST_DETAILS_TTL,
                () -> {

                    Artist artist = artistRepository.findById(artistId)
                            .orElseThrow(() -> new ArtistNotFoundException(artistId));

                    List<ArtistAlbumResponse> albums = albumRepository
                            .findVisibleByArtistId(artistId)
                            .stream()
                            .map(album -> new ArtistAlbumResponse(
                                    album.getAlbumId(),
                                    album.getName()
                            ))
                            .toList();

                    return new ArtistDetailsResponse(
                            artist.getArtistId(),
                            artist.getName(),
                            artist.getRoles(),
                            albums
                    );
                }
        );
    }

    @Override
    public AlbumDetailsResponse getAlbum(UUID albumId) {

        log.info("Album details requested. albumId={}", albumId);

        String cacheKey = cacheKeyGenerator.albumDetails(albumId);

        return cacheService.getOrLoad(
                cacheKey,
                AlbumDetailsResponse.class,
                CacheConstants.ALBUM_DETAILS_TTL,
                () -> {

                    Album album = albumRepository.findPublishedById(albumId)
                            .orElseThrow(() -> new AlbumNotFoundException(albumId));

                    List<AlbumArtistResponse> artists = album.getArtistIds()
                            .stream()
                            .map(this::toAlbumArtistResponse)
                            .toList();

                    List<AlbumSongResponse> songs = songRepository
                            .findByAlbumId(albumId)
                            .stream()
                            .map(song -> new AlbumSongResponse(
                                    song.getSongId(),
                                    song.getTitle(),
                                    song.getDurationInSeconds()
                            ))
                            .toList();

                    return new AlbumDetailsResponse(
                            album.getAlbumId(),
                            album.getName(),
                            album.getStatus(),
                            artists,
                            songs
                    );
                }
        );
    }

    private AlbumArtistResponse toAlbumArtistResponse(UUID artistId) {

        Artist artist = artistRepository.findById(artistId)
                .orElseThrow(() -> new ArtistNotFoundException(artistId));

        return new AlbumArtistResponse(
                artist.getArtistId(),
                artist.getName()
        );
    }

    @Override
    public SongDetailsResponse getSong(UUID songId) {

        log.info("Song details requested. songId={}", songId);

        String cacheKey = cacheKeyGenerator.songDetails(songId);

        return cacheService.getOrLoad(
                cacheKey,
                SongDetailsResponse.class,
                CacheConstants.SONG_DETAILS_TTL,
                () -> {

                    Song song = songRepository.findVisibleById(songId)
                            .orElseThrow(() -> new SongNotFoundException(songId));

                    return new SongDetailsResponse(
                            song.getSongId(),
                            song.getTitle(),
                            song.getDurationInSeconds(),
                            song.getAlbumId(),
                            song.getArtistIds()
                    );
                }
        );
    }
}
