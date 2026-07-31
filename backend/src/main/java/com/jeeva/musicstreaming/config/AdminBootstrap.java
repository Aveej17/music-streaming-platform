package com.jeeva.musicstreaming.config;

import com.jeeva.musicstreaming.identity.domain.enums.Role;
import com.jeeva.musicstreaming.identity.domain.enums.UserStatus;
import com.jeeva.musicstreaming.identity.domain.model.Email;
import com.jeeva.musicstreaming.identity.domain.model.Password;
import com.jeeva.musicstreaming.identity.domain.model.User;
import com.jeeva.musicstreaming.identity.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {

        Email email = new Email("admin@musicstreaming.com");

        log.info("Bootstrap: checking for administrator account. email={}", email.getValue());

        if (userRepository.existsByEmail(email)) {
            log.info("Bootstrap: administrator already exists. email={}", email.getValue());
            return;
        }

        User admin = User.createAdmin(
                "System Administrator",
                email,
                new Password(passwordEncoder.encode("Admin@123"))
        );

        userRepository.save(admin);

        log.info("Bootstrap: administrator created successfully. email={}, role={}",
                email.getValue(),
                Role.ROLE_ADMIN);
    }
}