package com.jeeva.musicstreaming.identity.security;

import com.jeeva.musicstreaming.identity.domain.model.User;
import io.jsonwebtoken.Claims;

public interface JwtService {

    String generateToken(User user);

    String extractSubject(String token);

    boolean isTokenValid(String token);

    Claims extractClaims(String token);
}