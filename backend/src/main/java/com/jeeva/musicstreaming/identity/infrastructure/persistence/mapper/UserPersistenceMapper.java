package com.jeeva.musicstreaming.identity.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.jeeva.musicstreaming.identity.domain.model.Email;
import com.jeeva.musicstreaming.identity.domain.model.Password;
import com.jeeva.musicstreaming.identity.domain.model.User;
import com.jeeva.musicstreaming.identity.infrastructure.persistence.entity.UserEntity;

@Component
public class UserPersistenceMapper {

    public UserEntity toEntity(User user) {

        if (user == null) {
            return null;
        }

        UserEntity entity = new UserEntity();

        entity.setId(user.getId());
        entity.setEmail(user.getEmail().getValue());
        entity.setPasswordHash(user.getPassword().getHash());
        entity.setDisplayName(user.getDisplayName());
        entity.setStatus(user.getStatus());
        entity.setRole(user.getRole());

        return entity;
    }

    public User toDomain(UserEntity entity) {

        if (entity == null) {
            return null;
        }

        return new User(
                entity.getId(),
                new Email(entity.getEmail()),
                new Password(entity.getPasswordHash()),
                entity.getDisplayName(),
                entity.getStatus(),
                entity.getRole()
        );
    }
}