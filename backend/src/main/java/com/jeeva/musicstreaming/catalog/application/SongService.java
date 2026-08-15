package com.jeeva.musicstreaming.catalog.application;

import com.jeeva.musicstreaming.catalog.domain.model.Album;
import com.jeeva.musicstreaming.catalog.domain.model.Song;
import com.jeeva.musicstreaming.catalog.domain.repository.AlbumRepository;
import com.jeeva.musicstreaming.catalog.domain.repository.ArtistRepository;
import com.jeeva.musicstreaming.catalog.domain.repository.SongRepository;
import com.jeeva.musicstreaming.catalog.dto.AddSongRequest;
import com.jeeva.musicstreaming.catalog.dto.AddSongResponse;
import com.jeeva.musicstreaming.catalog.exception.AlbumNotFoundException;
import com.jeeva.musicstreaming.catalog.exception.ArtistNotFoundException;
import com.jeeva.musicstreaming.storage.dto.UploadResult;
import com.jeeva.musicstreaming.storage.service.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SongService {

    private final SongRepository songRepository;
    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final StorageService storageService;

    public AddSongResponse addSong(
            UUID albumId,
            AddSongRequest request) {

        log.info("Song creation requested. albumId={}, title={}",
                albumId,
                request.title());

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new AlbumNotFoundException(albumId));

        validateArtists(request.artistIds());

        UploadResult upload = storageService.uploadAudio(
                request.file()
        );

        Song song = new Song(
                request.title(),
                request.durationInSeconds(),
                upload.objectKey(),
                albumId,
                request.artistIds()
        );

        Song savedSong = songRepository.save(song);

        album.addSong(savedSong.getSongId());

        albumRepository.save(album);

        log.info("Song created successfully. songId={}",
                savedSong.getSongId());

        return new AddSongResponse(
                savedSong.getSongId(),
                savedSong.getTitle(),
                savedSong.getDurationInSeconds(),
                savedSong.getAlbumId(),
                savedSong.getArtistIds()
        );
    }

    private void validateArtists(List<UUID> artistIds) {

        artistIds.forEach(id ->
                artistRepository.findById(id)
                        .orElseThrow(() -> new ArtistNotFoundException(id)));
    }
}
