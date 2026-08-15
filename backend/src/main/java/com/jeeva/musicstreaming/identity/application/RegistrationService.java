package com.jeeva.musicstreaming.identity.application;

import com.jeeva.musicstreaming.identity.domain.model.Email;
import com.jeeva.musicstreaming.identity.domain.model.Password;
import com.jeeva.musicstreaming.identity.domain.model.User;
import com.jeeva.musicstreaming.identity.domain.repository.UserRepository;
import com.jeeva.musicstreaming.identity.dto.RegisterUserRequest;
import com.jeeva.musicstreaming.identity.dto.RegisterUserResponse;
import com.jeeva.musicstreaming.identity.exception.EmailAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final Logger log =
            LoggerFactory.getLogger(RegistrationService.class);

    @Transactional
    public RegisterUserResponse register(RegisterUserRequest request) {

        log.info("Received registration request. email={}", request.email());

        Email email = new Email(request.email());

        log.debug("Checking whether email={} already exists", email.getValue());

        if (userRepository.existsByEmail(email)) {
            log.warn("Registration rejected. Duplicate email={}", email.getValue());
            throw new EmailAlreadyExistsException(email.getValue());
        }

        log.debug("validating password for user with email={}", email.getValue());
        Password.validate(request.password());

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
