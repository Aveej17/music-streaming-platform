package com.jeeva.musicstreaming.identity.application;

import com.jeeva.musicstreaming.common.exception.GlobalExceptionHandler;
import com.jeeva.musicstreaming.identity.domain.model.Email;
import com.jeeva.musicstreaming.identity.domain.model.User;
import com.jeeva.musicstreaming.identity.domain.repository.UserRepository;
import com.jeeva.musicstreaming.identity.dto.LoginRequest;
import com.jeeva.musicstreaming.identity.dto.LoginResponse;
import com.jeeva.musicstreaming.identity.exception.InvalidCredentialsException;
import com.jeeva.musicstreaming.identity.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)

public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private static final Logger log =
            LoggerFactory.getLogger(AuthService.class);

    public LoginResponse login(LoginRequest request) {

        log.info("Login request received for email={}", request.email());

        Email email = new Email(request.email());

        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword().getHash())) {

            log.warn("Invalid credentials for email={}", request.email());

            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user);

        log.info("Login successful for user={}", user.getId());

        return new LoginResponse(token);
    }

}
