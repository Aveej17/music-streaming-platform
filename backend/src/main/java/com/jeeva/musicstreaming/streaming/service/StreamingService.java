package com.jeeva.musicstreaming.streaming.service;

import com.jeeva.musicstreaming.streaming.dto.StreamResponse;

import java.util.UUID;

public interface StreamingService {

    StreamResponse streamSong(UUID songId);

}