package com.jeeva.musicstreaming.identity.domain.repository;

import com.jeeva.musicstreaming.identity.domain.model.Email;
import com.jeeva.musicstreaming.identity.domain.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findByEmail(Email email);

    boolean existsByEmail(Email email);

    User save(User user);

    Optional<User> findById(UUID uuid);
}
