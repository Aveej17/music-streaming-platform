package com.jeeva.musicstreaming.identity.domain.model;

import com.jeeva.musicstreaming.identity.exception.WeakPasswordException;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.regex.Pattern;

public class Password {

    private static final int MIN_LENGTH = 8;

    private static final Pattern UPPERCASE =
            Pattern.compile(".*[A-Z].*");

    private static final Pattern LOWERCASE =
            Pattern.compile(".*[a-z].*");

    private static final Pattern DIGIT =
            Pattern.compile(".*\\d.*");

    private static final Pattern SPECIAL =
            Pattern.compile(".*[!@#$%^&*()].*");

    private final String hash;

    public Password(String hash) {
        this.hash = hash;
    }

    public static void validate(String rawPassword) {

        Objects.requireNonNull(rawPassword);

        if (rawPassword.length() < MIN_LENGTH) {
            throw new WeakPasswordException(
                    "Password must contain at least 8 characters."
            );
        }

        if (!UPPERCASE.matcher(rawPassword).matches()) {
            throw new WeakPasswordException(
                    "Password must contain an uppercase letter."
            );
        }

        if (!LOWERCASE.matcher(rawPassword).matches()) {
            throw new WeakPasswordException(
                    "Password must contain a lowercase letter."
            );
        }

        if (!DIGIT.matcher(rawPassword).matches()) {
            throw new WeakPasswordException(
                    "Password must contain a number."
            );
        }

        if (!SPECIAL.matcher(rawPassword).matches()) {
            throw new WeakPasswordException(
                    "Password must contain a special character."
            );
        }
    }

    public String getHash() {
        return hash;
    }
}