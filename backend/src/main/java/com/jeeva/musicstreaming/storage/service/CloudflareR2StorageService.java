package com.jeeva.musicstreaming.storage.service;

import com.jeeva.musicstreaming.storage.exception.EmptyFileException;
import com.jeeva.musicstreaming.storage.exception.FileTooLargeException;
import com.jeeva.musicstreaming.storage.exception.StorageException;
import com.jeeva.musicstreaming.storage.config.StorageProperties;
import com.jeeva.musicstreaming.storage.dto.UploadResult;
import com.jeeva.musicstreaming.storage.exception.UnsupportedAudioFormatException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;


import java.time.Duration;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudflareR2StorageService
        implements StorageService {
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final StorageProperties properties;

    private static final long MAX_SIZE = 25 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "mp3",
            "wav",
            "flac",
            "aac",
            "ogg",
            "m4a"
    );

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "audio/mpeg",
            "audio/wav",
            "audio/x-wav",
            "audio/flac",
            "audio/aac",
            "audio/ogg",
            "audio/mp4"
    );

    @Override
    public UploadResult uploadAudio(MultipartFile file) {

        log.info("Uploading audio to Cloudflare R2...");
        log.info("Original File : {}", file.getOriginalFilename());
        log.info("Content Type  : {}", file.getContentType());
        log.info("Size          : {} bytes", file.getSize());

        validateAudioFile(file);

        try {

            String objectKey = generateObjectKey(file.getOriginalFilename());

            log.info("Generated object key : {}", objectKey);

            PutObjectRequest request =
                    PutObjectRequest.builder()
                            .bucket(properties.getBucket())
                            .key(objectKey)
                            .contentType(file.getContentType())
                            .build();

            log.debug("Sending PutObject request...");
            log.debug("Bucket : {}", properties.getBucket());
            log.debug("Key    : {}", objectKey);

            s3Client.putObject(
                    request,
                    RequestBody.fromBytes(file.getBytes())
            );

            log.info("Upload successful. key={}", objectKey);

            return new UploadResult(
                    objectKey,
                    file.getOriginalFilename(),
                    file.getSize(),
                    file.getContentType()
            );

        } catch (Exception ex) {

            log.error("Cloudflare R2 upload failed.", ex);

            throw new StorageException(
                    "Failed to upload audio.",
                    ex
            );
        }
    }

    @Override
    public void delete(String objectKey) {

        DeleteObjectRequest request =
                DeleteObjectRequest.builder()
                        .bucket(properties.getBucket())
                        .key(objectKey)
                        .build();

        s3Client.deleteObject(request);

        log.info("Deleted audio. key={}", objectKey);
    }

    @Override
    public String generateSignedUrl(String objectKey) {

        log.info("Generating signed URL. objectKey={}", objectKey);

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(properties.getBucket())
                .key(objectKey)
                .build();

        GetObjectPresignRequest presignRequest =
                GetObjectPresignRequest.builder()
                        .signatureDuration(Duration.ofMinutes(10))  // Assigns the expiry of 10 minutes for the V1
                        .getObjectRequest(getObjectRequest)
                        .build();

        PresignedGetObjectRequest presignedRequest =
                s3Presigner.presignGetObject(presignRequest);

        log.info("Signed URL generated successfully.");

        return presignedRequest.url().toString();

    }

    private String generateObjectKey(String originalFilename) {

        String extension = "";

        int index = originalFilename.lastIndexOf('.');

        if (index != -1) {
            extension = originalFilename.substring(index);
        }

        return "songs/" + UUID.randomUUID() + extension;
    }


    private void validateAudioFile(MultipartFile file) {

        if (file.isEmpty()) {
            throw new EmptyFileException();
        }

        if (file.getSize() > MAX_SIZE) {
            throw new FileTooLargeException(MAX_SIZE);
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !ALLOWED_CONTENT_TYPES.contains(contentType)) {

            throw new UnsupportedAudioFormatException(
                    "Unsupported content type: " + contentType
            );
        }

        String extension = getExtension(file);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {

            throw new UnsupportedAudioFormatException(
                    "Unsupported file extension: " + extension
            );
        }
    }

    private String getExtension(MultipartFile file) {

        String filename = file.getOriginalFilename();

        if (filename == null || !filename.contains(".")) {
            return "";
        }

        return filename.substring(filename.lastIndexOf('.') + 1)
                .toLowerCase();
    }
}