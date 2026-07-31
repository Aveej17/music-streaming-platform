package com.jeeva.musicstreaming.identity.infrastructure.persistence.entity;

import com.jeeva.musicstreaming.identity.domain.enums.Role;
import com.jeeva.musicstreaming.identity.domain.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "users")
@Data
public class UserEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String displayName;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
}