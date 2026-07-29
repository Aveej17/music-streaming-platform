package com.jeeva.musicstreaming.identity.domain.model;

import com.jeeva.musicstreaming.identity.exception.InvalidEmailException;

import java.util.Objects;
import java.util.regex.Pattern;

public class Email {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );

    private final String value;

    public Email(String value) {

        Objects.requireNonNull(value, "Email cannot be null");

        String normalized = value.trim().toLowerCase();

        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new InvalidEmailException(normalized);
        }

        this.value = normalized;
    }

    public String getValue() {
        return value;
    }
}