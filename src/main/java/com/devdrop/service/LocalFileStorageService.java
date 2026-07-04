package com.devdrop.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "file.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements FileStorageService {

    private final Path rootLocation;

    public LocalFileStorageService(@Value("${file.storage.local.path}") String storagePath) throws IOException {
        this.rootLocation = Paths.get(storagePath).toAbsolutePath().normalize();
        Files.createDirectories(rootLocation);
    }

    @Override
    public String store(MultipartFile file) throws IOException {
        String filename = UUID.randomUUID() + ".pdf";
        Path destination = rootLocation.resolve(filename);
        Files.copy(file.getInputStream(), destination);
        return filename;
    }

    @Override
    public Resource loadAsResource(String storedPath) throws IOException {
        try {
            Path filePath = rootLocation.resolve(storedPath).normalize();
            if (!filePath.startsWith(rootLocation)) {
                throw new IOException("Invalid file path");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new IOException("File not found: " + storedPath);
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new IOException("File not found: " + storedPath, ex);
        }
    }

    @Override
    public void delete(String storedPath) throws IOException {
        Path filePath = rootLocation.resolve(storedPath).normalize();
        if (filePath.startsWith(rootLocation)) {
            Files.deleteIfExists(filePath);
        }
    }
}
