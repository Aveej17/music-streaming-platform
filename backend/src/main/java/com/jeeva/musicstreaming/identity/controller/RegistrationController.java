package com.jeeva.musicstreaming.identity.controller;

import com.jeeva.musicstreaming.identity.application.RegistrationService;
import com.jeeva.musicstreaming.identity.dto.RegisterUserRequest;
import com.jeeva.musicstreaming.identity.dto.RegisterUserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;
    private static final Logger log =
            LoggerFactory.getLogger(RegistrationController.class);

    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponse> register(
            @Valid @RequestBody RegisterUserRequest request) {

        log.info(
                "Received HTTP POST /api/v1/auth/register. email={}",
                request.email()
        );

        RegisterUserResponse response =
                registrationService.register(request);

        log.info(
                "Returning HTTP 201 Created. userId={}",
                response.id()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}