package com.enterprise.storage.validation;

import com.enterprise.storage.exception.FileValidationException;
import com.enterprise.storage.properties.GcsProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Validates that a local file is a valid, non-empty ZIP archive under the size limit.
 * Adheres to the Single Responsibility Principle (SRP).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ZipFileValidator implements FileValidator {

    private static final byte[] ZIP_MAGIC = {0x50, 0x4B, 0x03, 0x04};

    private final GcsProperties props;

    @Override
    public boolean supports(String filename) {
        return filename != null && filename.toLowerCase().endsWith(".zip");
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

        // Magic byte check — read only the first 4 bytes
        try (InputStream in = Files.newInputStream(filePath)) {
            byte[] header = in.readNBytes(4);
            if (header.length < 4
                || header[0] != ZIP_MAGIC[0]
                || header[1] != ZIP_MAGIC[1]
                || header[2] != ZIP_MAGIC[2]
                || header[3] != ZIP_MAGIC[3]) {
                throw new FileValidationException(
                    "Not a valid ZIP archive — magic bytes mismatch (expected PK\\x03\\x04).");
            }
        } catch (FileValidationException e) {
            throw e;
        } catch (IOException e) {
            throw new FileValidationException("Failed to read file header: " + e.getMessage());
        }

        log.debug("ZIP validation successful for file: {}", filePath);
    }

    @Override
    public String getContentType(Path filePath) {
        return "application/zip";
    }
}
