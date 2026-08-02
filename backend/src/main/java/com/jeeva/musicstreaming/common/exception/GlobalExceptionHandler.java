package com.jeeva.musicstreaming.common.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.jeeva.musicstreaming.catalog.exception.AlbumCannotBePublishedException;
import com.jeeva.musicstreaming.catalog.exception.AlbumNotFoundException;
import com.jeeva.musicstreaming.catalog.exception.ArtistNotFoundException;
import com.jeeva.musicstreaming.common.exception.enums.ErrorCode;
import com.jeeva.musicstreaming.identity.exception.EmailAlreadyExistsException;
import com.jeeva.musicstreaming.identity.exception.InvalidCredentialsException;
import com.jeeva.musicstreaming.identity.exception.InvalidEmailException;
import com.jeeva.musicstreaming.identity.exception.WeakPasswordException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleEmailAlreadyExists(
            EmailAlreadyExistsException ex,
            HttpServletRequest request) {

        return buildError(
                HttpStatus.CONFLICT,
                ErrorCode.EMAIL_ALREADY_EXISTS,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(InvalidEmailException.class)
    public ResponseEntity<ApiError> handleInvalidEmail(
            InvalidEmailException ex,
            HttpServletRequest request) {

        log.warn("Business exception: {}", ex.getMessage(), ex);

        return buildError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.INVALID_EMAIL,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(WeakPasswordException.class)
    public ResponseEntity<ApiError> handleWeakPassword(
            WeakPasswordException ex,
            HttpServletRequest request) {

        log.warn("Business exception: {}", ex.getMessage(), ex);

        return buildError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.WEAK_PASSWORD,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request) {

        log.error("Unhandled exception", ex);

        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.INTERNAL_SERVER_ERROR,
                "Something went wrong.",
                request
        );
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiError> handleInvalidCredentials(
            InvalidCredentialsException ex,
            HttpServletRequest request) {

        log.warn("Business exception: {}", ex.getMessage(), ex);

        return buildError(
                HttpStatus.UNAUTHORIZED,
                ErrorCode.INVALID_CREDENTIALS,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        if (UUID.class.equals(ex.getRequiredType())) {

            log.warn("Invalid UUID supplied. value={}", ex.getValue());

            ApiError error = new ApiError(
                    Instant.now(),
                    HttpStatus.BAD_REQUEST.value(),
                    ErrorCode.INVALID_UUID,
                    "Invalid UUID: " + ex.getValue(),
                    request.getRequestURI()
            );

            return ResponseEntity
                    .badRequest()
                    .body(error);
        }

        throw ex;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        log.warn("Business exception: {}", ex.getMessage(), ex);

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed.");

        return buildError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_FAILED,
                message,
                request
        );
    }

    @ExceptionHandler(ArtistNotFoundException.class)
    public ResponseEntity<ApiError> handleArtistNotFound(
            ArtistNotFoundException ex,
            HttpServletRequest request) {

        log.warn("Artist not found.", ex);

        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                ErrorCode.ARTIST_NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(AlbumNotFoundException.class)
    public ResponseEntity<ApiError> handleAlbumNotFound(
            AlbumNotFoundException ex,
            HttpServletRequest request) {

        log.warn("Album not found.", ex);

        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                ErrorCode.ALBUM_NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(AlbumCannotBePublishedException.class)
    public ResponseEntity<ApiError> handleCannotPublished(
            AlbumCannotBePublishedException ex,
            HttpServletRequest request) {

        log.warn("Album cannot be published because it contains no songs.", ex);

        return buildError(
                HttpStatus.CONFLICT,
                ErrorCode.ALBUM_CANNOT_BE_PUBLISHED,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(InvalidSortFieldException.class)
    public ResponseEntity<ApiError> handleInvalidSortField(
            InvalidSortFieldException ex,
            HttpServletRequest request) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.INVALID_SORT_FIELD,
                ex.getMessage(),
                request
        );
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        Throwable cause = ex.getMostSpecificCause();

        if (cause instanceof InvalidFormatException invalidFormatException &&
                UUID.class.equals(invalidFormatException.getTargetType())) {

            String field = invalidFormatException.getPath().isEmpty()
                    ? "unknown"
                    : invalidFormatException.getPath().get(0).getFieldName();

            return buildError(
                    HttpStatus.BAD_REQUEST,
                    ErrorCode.INVALID_UUID,
                    field + " contains an invalid UUID.",
                    request
            );
        }

        log.warn("Malformed request body.", ex);

        return buildError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_FAILED,
                "Malformed request body.",
                request
        );
    }

    private ResponseEntity<ApiError> buildError(
            HttpStatus status,
            ErrorCode errorCode,
            String message,
            HttpServletRequest request) {

        ApiError error = new ApiError(
                Instant.now(),
                status.value(),
                errorCode,
                message,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(status)
                .body(error);
    }
}