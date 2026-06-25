package com.enterprise.storage.validation;

import com.enterprise.storage.exception.FileValidationException;
import com.enterprise.storage.properties.GcsProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Fallback validator that validates generic files.
 * Adheres to the Single Responsibility Principle (SRP) and Open/Closed Principle (OCP).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultFileValidator implements FileValidator {

    private final GcsProperties props;

    @Override
    public boolean supports(String filename) {
        // Fallback validator supports everything
        return true;
    }

    @Override
    public void validate(Path filePath) {
        if (filePath == null) {
            throw new FileValidationException("File path cannot be null.");
        }

        if (!Files.exists(filePath)) {
            throw new FileValidationException("File not found: " + filePath);
        }

        long fileSize;
        try {
            fileSize = Files.size(filePath);
        } catch (IOException e) {
            throw new FileValidationException("Cannot read file size: " + e.getMessage());
        }

        if (fileSize == 0) {
            throw new FileValidationException("File is empty: " + filePath);
        }

        long maxBytes = props.getUpload().getMaxSizeBytes();
        if (fileSize > maxBytes) {
            throw new FileValidationException(String.format(
                "File size %d bytes exceeds limit of %d bytes.",
                fileSize, maxBytes));
        }

        log.debug("Default validation successful for file: {}", filePath);
    }

    @Override
    public String getContentType(Path filePath) {
        try {
            String contentType = Files.probeContentType(filePath);
            if (contentType != null && !contentType.isBlank()) {
                return contentType;
            }
        } catch (IOException e) {
            log.warn("Failed to probe content type for '{}': {}", filePath, e.getMessage());
        }
        return "application/octet-stream";
    }
}
