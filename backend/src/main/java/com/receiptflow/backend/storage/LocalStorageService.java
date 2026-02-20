package com.receiptflow.backend.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

public class LocalStorageService implements StorageService {
    private final Path basePath;

    public LocalStorageService(String basePath) {
        this.basePath = Paths.get(basePath);
    }

    @Override
    public String store(MultipartFile file) {
        try {
            Files.createDirectories(basePath);
            String originalName = StringUtils.cleanPath(file.getOriginalFilename());
            String fileName = UUID.randomUUID() + "-" + originalName;
            Path destination = basePath.resolve(fileName);
            Files.copy(file.getInputStream(), destination);
            return destination.toString();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store file", ex);
        }
    }
}
