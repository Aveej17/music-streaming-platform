package com.jeeva.musicstreaming.identity.infrastructure.persistence.repository;

import com.jeeva.musicstreaming.identity.domain.model.Email;
import com.jeeva.musicstreaming.identity.domain.model.User;
import com.jeeva.musicstreaming.identity.domain.repository.UserRepository;
import com.jeeva.musicstreaming.identity.infrastructure.persistence.entity.UserEntity;
import com.jeeva.musicstreaming.identity.infrastructure.persistence.mapper.UserPersistenceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final UserPersistenceMapper userPersistenceMapper;
    private final JpaUserRepository jpaUserRepository;

    @Override
    public Optional<User> findByEmail(Email email) {
        return jpaUserRepository
                .findByEmail(email.getValue())
                .map(userPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaUserRepository.existsByEmail(email.getValue());
    }

    @Override
    public User save(User user) {


        log.debug("Mapping domain user to persistence entity.");

        UserEntity entity = userPersistenceMapper.toEntity(user);

        log.debug("Saving user to database.");

        UserEntity saved = jpaUserRepository.save(entity);

        log.debug("Mapping persisted entity back to domain.");

        return userPersistenceMapper.toDomain(saved);
    }
}
