package com.jeeva.musicstreaming.catalog.application;

import com.jeeva.musicstreaming.catalog.domain.model.Artist;
import com.jeeva.musicstreaming.catalog.domain.repository.ArtistRepository;

import com.jeeva.musicstreaming.catalog.dto.CreateArtistRequest;
import com.jeeva.musicstreaming.catalog.dto.CreateArtistResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistRepository artistRepository;

    public CreateArtistResponse createArtist(CreateArtistRequest request) {

        log.info("Artist creation requested. name={}, roles={}",
                request.name(),
                request.roles());

        Artist artist = new Artist(
                request.name(),
                request.roles()
        );

        Artist savedArtist = artistRepository.save(artist);

        log.info("Artist created successfully. artistId={}",
                savedArtist.getArtistId());

        return new CreateArtistResponse(
                savedArtist.getArtistId(),
                savedArtist.getName(),
                savedArtist.getRoles()
        );
    }
}