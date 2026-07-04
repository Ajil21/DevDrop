package com.devdrop.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Stub implementation for cloud storage (S3, GCS, etc.).
 * Activate with file.storage.type=cloud and implement provider-specific logic.
 */
@Service
@ConditionalOnProperty(name = "file.storage.type", havingValue = "cloud")
public class CloudFileStorageService implements FileStorageService {

    @Override
    public String store(MultipartFile file) throws IOException {
        throw new UnsupportedOperationException(
                "Cloud storage is not configured. Implement CloudFileStorageService for your provider.");
    }

    @Override
    public Resource loadAsResource(String storedPath) throws IOException {
        throw new UnsupportedOperationException(
                "Cloud storage is not configured. Implement CloudFileStorageService for your provider.");
    }

    @Override
    public void delete(String storedPath) throws IOException {
        throw new UnsupportedOperationException(
                "Cloud storage is not configured. Implement CloudFileStorageService for your provider.");
    }
}
