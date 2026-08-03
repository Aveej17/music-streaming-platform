package com.jeeva.musicstreaming.catalog.application;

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

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogQueryServiceImpl
        implements CatalogQueryService {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final SongRepository songRepository;

    @Override
    public SearchResponse search(String query) {

        log.info("Searching catalog. query={}", query);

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

    @Override
    public Page<ArtistSummaryResponse> browseArtists(Pageable pageable) {

        PageableValidator.validateSortFields(
                pageable,
                AllowedSortFields.ARTIST
        );

        log.info("Browse artists requested.");

        return artistRepository
                .findAll(pageable)
                .map(artist -> new ArtistSummaryResponse(
                        artist.getArtistId(),
                        artist.getName(),
                        artist.getRoles()
                ));
    }

    @Override
    public Page<AlbumSummaryResponse> browseAlbums(Pageable pageable) {

        PageableValidator.validateSortFields(
                pageable,
                AllowedSortFields.ALBUM
        );

        log.info("Browse albums requested.");

        return albumRepository
                .findVisibleAlbums(pageable)
                .map(album -> new AlbumSummaryResponse(
                        album.getAlbumId(),
                        album.getName(),
                        album.getStatus(),
                        album.getArtistIds(),
                        album.getSongIds().size()
                ));
    }

    @Override
    public Page<SongSummaryResponse> browseSongs(Pageable pageable) {

        PageableValidator.validateSortFields(
                pageable,
                AllowedSortFields.SONG
        );

        log.info("Browse songs requested.");

        return songRepository
                .findVisibleSongs(pageable)
                .map(song -> new SongSummaryResponse(
                        song.getSongId(),
                        song.getTitle(),
                        song.getDurationInSeconds(),
                        song.getAlbumId(),
                        song.getArtistIds()
                ));
    }

    @Override
    public ArtistDetailsResponse getArtist(UUID artistId) {

        log.info("Artist details requested. artistId={}", artistId);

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

    @Override
    public AlbumDetailsResponse getAlbum(UUID albumId) {

        log.info("Album details requested. albumId={}", albumId);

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
}