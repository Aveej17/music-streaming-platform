package com.jeeva.musicstreaming.common.exception;


import com.jeeva.musicstreaming.catalog.exception.*;
import com.jeeva.musicstreaming.storage.exception.EmptyFileException;
import com.jeeva.musicstreaming.storage.exception.FileTooLargeException;
import com.jeeva.musicstreaming.storage.exception.StorageException;
import com.jeeva.musicstreaming.common.exception.enums.ErrorCode;
import com.jeeva.musicstreaming.identity.exception.EmailAlreadyExistsException;
import com.jeeva.musicstreaming.identity.exception.InvalidCredentialsException;
import com.jeeva.musicstreaming.identity.exception.InvalidEmailException;
import com.jeeva.musicstreaming.identity.exception.WeakPasswordException;
import com.jeeva.musicstreaming.storage.exception.UnsupportedAudioFormatException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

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

    @ExceptionHandler({
            CannotCreateTransactionException.class,
            DataAccessResourceFailureException.class
    })
    public ResponseEntity<ApiError> handleDatabaseUnavailable(
            Exception ex,
            HttpServletRequest request) {

        log.error("Database unavailable. path={}", request.getRequestURI(), ex);

        return buildError(
                HttpStatus.SERVICE_UNAVAILABLE,
                ErrorCode.DATABASE_UNAVAILABLE,
                "Database is temporarily unavailable. Please try again later.",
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

    @ExceptionHandler(SongNotFoundException.class)
    public ResponseEntity<ApiError> handleInvalidSortField(
            SongNotFoundException ex,
            HttpServletRequest request) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.SONG_NOT_FOUND,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(StorageException.class)
    public ResponseEntity<ApiError> handleStorageException(
            StorageException ex,
            HttpServletRequest request) {

        log.error("Storage operation failed.", ex);

        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.FILE_UPLOAD_FAILED,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(EmptyFileException.class)
    public ResponseEntity<ApiError> handleEmptyFile(
            EmptyFileException ex,
            HttpServletRequest request) {

        log.warn("Empty file upload attempted.");

        return buildError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.EMPTY_FILE,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(FileTooLargeException.class)
    public ResponseEntity<ApiError> handleFileTooLarge(
            FileTooLargeException ex,
            HttpServletRequest request) {

        log.warn("File size exceeds maximum limit.");

        return buildError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.FILE_TOO_LARGE,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(UnsupportedAudioFormatException.class)
    public ResponseEntity<ApiError> handleFileTooLarge(
            UnsupportedAudioFormatException ex,
            HttpServletRequest request) {

        log.warn("UnsupportedAudioFormat file provided");

        return buildError(
                HttpStatus.BAD_REQUEST,
                ErrorCode.UNSUPPORTED_AUDIO_FORMAT,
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
