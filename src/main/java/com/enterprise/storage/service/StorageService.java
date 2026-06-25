package com.enterprise.storage.service;

import com.enterprise.storage.adapter.StorageAdapter;
import com.enterprise.storage.exception.StorageException;
import com.enterprise.storage.validation.DefaultFileValidator;
import com.enterprise.storage.validation.FileValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Business logic layer coordinates storage operations.
 *
 * Adheres to:
 *  - Single Responsibility Principle (SRP): delegates validation and key generation
 *  - Dependency Inversion Principle (DIP): depends on abstractions (StorageAdapter, FileValidator, ObjectKeyGenerator)
 *  - Open/Closed Principle (OCP): supports arbitrary file formats by dynamically picking validators.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StorageService {

    private final StorageAdapter adapter;
    private final List<FileValidator> validators;
    private final ObjectKeyGenerator keyGenerator;

    /**
     * Validates and uploads a file to storage.
     *
     * @param filePath absolute path to the local file
     * @return object key assigned to the uploaded file
     */
    public String upload(Path filePath) {
        String filename = filePath.getFileName().toString();
        FileValidator validator = resolveValidator(filename);

        log.debug("Selected validator '{}' for file '{}'", validator.getClass().getSimpleName(), filename);
        validator.validate(filePath);

        byte[] content = readAllBytes(filePath);
        String objectKey = keyGenerator.generateKey(filename);
        String contentType = validator.getContentType(filePath);

        log.info("Uploading '{}' (MIME: {}) → GCS key '{}'", filePath, contentType, objectKey);
        adapter.upload(objectKey, content, contentType);

        return objectKey;
    }

    /**
     * Downloads every file in the storage bucket to {@code outputDir}.
     *
     * @param outputDir local directory to save files into
     * @return number of files downloaded
     */
    public int downloadAll(Path outputDir) {
        return adapter.downloadAll(outputDir);
    }

    private FileValidator resolveValidator(String filename) {
        // First try to find a specific validator (e.g. ZipFileValidator)
        return validators.stream()
            .filter(v -> !(v instanceof DefaultFileValidator) && v.supports(filename))
            .findFirst()
            // If none matches, fall back to the DefaultFileValidator catch-all
            .orElseGet(() -> validators.stream()
                .filter(v -> v instanceof DefaultFileValidator)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No file validator available in the application context")));
    }

    private byte[] readAllBytes(Path path) {
        try {
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new StorageException("Cannot read file bytes: " + e.getMessage(), e, "FILE_READ_FAILURE");
        }
    }
}
