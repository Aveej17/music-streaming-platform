package com.jeeva.musicstreaming.identity.domain.model;

import com.jeeva.musicstreaming.identity.domain.enums.Role;
import com.jeeva.musicstreaming.identity.domain.enums.UserStatus;


import java.util.UUID;

public class User {

    private final UUID id;
    private final Email email;
    private Password password;
    private String displayName;
    private UserStatus status;
    private Role role;

    public User(
            UUID id,
            Email email,
            Password password,
            String displayName,
            UserStatus status,
            Role role) {

        this.id = id;
        this.email = email;
        this.password = password;
        this.displayName = displayName;
        this.status = status;
        this.role = role;
    }

    public static User createAdmin(
            String displayName,
            Email email,
            Password password) {

        return new User(
                UUID.randomUUID(),
                email,
                password,
                displayName,
                UserStatus.ACTIVE,
                Role.ROLE_ADMIN
        );
    }

    public User(
            String displayName,
            Email email,
            Password password
    ) {
        this.id = UUID.randomUUID();
        this.email = email;
        this.password = password;
        this.displayName = displayName;
        this.status = UserStatus.ACTIVE;
        this.role = Role.ROLE_USER;
    }
    public Role getRole() {
        return role;
    }
    public UUID getId() {
        return id;
    }

    public Email getEmail() {
        return this.email;
    }

    public Password getPassword() {
        return this.password;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public UserStatus getStatus() {
        return this.status;
    }
}
