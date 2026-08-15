package com.jeeva.musicstreaming.identity.security;

import com.jeeva.musicstreaming.identity.domain.model.User;
import com.jeeva.musicstreaming.identity.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService {

    private final UserRepository userRepository;

    public UserDetails loadUserById(String userId) {

        log.debug("Loading user details. userId={}", userId);

        User user = (User) userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> {
                    log.warn("User not found. userId={}", userId);
                    return new UsernameNotFoundException("User not found.");
                });

        log.debug("User loaded successfully. userId={}, role={}",
                user.getId(),
                user.getRole());

        return new CustomUserDetails(
                user.getId(),
                user.getEmail().getValue(),
                user.getPassword().getHash(),
                user.getRole()
        );
    }
}
