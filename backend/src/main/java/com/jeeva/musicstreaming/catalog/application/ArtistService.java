package com.jeeva.musicstreaming.catalog.application;

import com.jeeva.musicstreaming.cache.VersionService;
import com.jeeva.musicstreaming.catalog.domain.model.Artist;
import com.jeeva.musicstreaming.catalog.domain.repository.ArtistRepository;
import com.jeeva.musicstreaming.catalog.dto.CreateArtistRequest;
import com.jeeva.musicstreaming.catalog.dto.CreateArtistResponse;
import com.jeeva.musicstreaming.catalog.dto.UpdateArtistRequest;
import com.jeeva.musicstreaming.catalog.dto.UpdateArtistResponse;
import com.jeeva.musicstreaming.catalog.exception.ArtistNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistRepository artistRepository;
    private final VersionService versionService;

    @Transactional
    public CreateArtistResponse createArtist(CreateArtistRequest request) {

        log.info(
                "Artist creation requested. name={}, roles={}",
                request.name(),
                request.roles()
        );

        Artist artist = new Artist(
                request.name(),
                request.roles()
        );

        Artist savedArtist = artistRepository.save(artist);

        log.info(
                "Artist created successfully. artistId={}",
                savedArtist.getArtistId()
        );

        return new CreateArtistResponse(
                savedArtist.getArtistId(),
                savedArtist.getName(),
                savedArtist.getRoles()
        );
    }

    @Transactional
    public UpdateArtistResponse updateArtist(
            UUID artistId,
            UpdateArtistRequest request
    ) {

        log.info(
                "Artist update requested. artistId={}",
                artistId
        );

        Artist artist = artistRepository.findById(artistId)
                .orElseThrow(() -> new ArtistNotFoundException(artistId));

        artist.setName(request.name());
        artist.setRoles(request.roles());

        Artist updatedArtist = artistRepository.save(artist);

        versionService.incrementArtistVersion(
                updatedArtist.getArtistId()
        );

        log.debug(
                "Artist cache version incremented. artistId={}",
                updatedArtist.getArtistId()
        );

        log.info(
                "Artist updated successfully. artistId={}",
                updatedArtist.getArtistId()
        );

        return new UpdateArtistResponse(
                updatedArtist.getArtistId(),
                updatedArtist.getName(),
                updatedArtist.getRoles()
        );
    }
}
