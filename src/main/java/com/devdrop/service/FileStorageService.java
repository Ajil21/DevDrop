package com.devdrop.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileStorageService {

    String store(MultipartFile file) throws IOException;

    Resource loadAsResource(String storedPath) throws IOException;

    void delete(String storedPath) throws IOException;
}
