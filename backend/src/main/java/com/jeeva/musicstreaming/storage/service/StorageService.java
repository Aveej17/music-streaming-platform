package com.jeeva.musicstreaming.storage.service;


import com.jeeva.musicstreaming.storage.dto.UploadResult;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    UploadResult uploadAudio(MultipartFile file);

    void delete(String objectKey);

    String generateSignedUrl(String objectKey);
}