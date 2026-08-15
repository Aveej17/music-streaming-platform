package com.jeeva.musicstreaming.common.exception;

import com.jeeva.musicstreaming.common.exception.enums.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void returnsServiceUnavailableWhenDatabaseCannotBeReached() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/v1/admin/albums");

        ResponseEntity<ApiError> response = exceptionHandler.handleDatabaseUnavailable(
                new DataAccessResourceFailureException("Primary unavailable"),
                request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody())
                .extracting(ApiError::errorCode)
                .isEqualTo(ErrorCode.DATABASE_UNAVAILABLE);
    }
}
