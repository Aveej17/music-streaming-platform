package com.jeeva.musicstreaming.identity.application;

import com.jeeva.musicstreaming.identity.domain.model.Email;
import com.jeeva.musicstreaming.identity.domain.model.Password;
import com.jeeva.musicstreaming.identity.domain.model.User;
import com.jeeva.musicstreaming.identity.domain.repository.UserRepository;
import com.jeeva.musicstreaming.identity.dto.RegisterUserRequest;
import com.jeeva.musicstreaming.identity.dto.RegisterUserResponse;
import com.jeeva.musicstreaming.identity.exception.EmailAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterUserResponse register(RegisterUserRequest request) {

        log.info("Received registration request. email={}", request.email());

        Email email = new Email(request.email());

        log.debug("Checking whether email={} already exists", email.getValue());

        if (userRepository.existsByEmail(email)) {
            log.warn("Registration rejected. Duplicate email={}", email.getValue());
            throw new EmailAlreadyExistsException(email.getValue());
        }

        log.debug("Encoding password.");

        Password password = new Password(
                passwordEncoder.encode(request.password())
        );

        User user = new User(
                request.displayName(),
                email,
                password
        );

        log.debug("Persisting user. displayName={}", user.getDisplayName());

        User savedUser = userRepository.save(user);

        log.info(
                "User registered successfully. userId={}, email={}",
                savedUser.getId(),
                savedUser.getEmail().getValue()
        );

        return new RegisterUserResponse(
                savedUser.getId(),
                savedUser.getDisplayName(),
                savedUser.getEmail().getValue()
        );
    }
}