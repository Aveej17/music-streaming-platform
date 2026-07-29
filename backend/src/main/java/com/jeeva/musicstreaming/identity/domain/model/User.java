package com.jeeva.musicstreaming.identity.domain.model;

import com.jeeva.musicstreaming.identity.domain.enums.UserStatus;


import java.util.UUID;

public class User {

    UUID id;

    Email email;

    Password password;

    String displayName;

    public User(UUID id,
                Email email,
                Password password,
                String displayName,
                UserStatus status) {

        this.id = id;
        this.email = email;
        this.password = password;
        this.displayName = displayName;
        this.status = status;
    }

    UserStatus status;

    public User(
            String displayName,
            Email email,
            Password password

    ) {
        this.email = email;
        this.password = password;
        this.displayName = displayName;
        this.status = UserStatus.ACTIVE;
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
