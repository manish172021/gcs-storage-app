package com.enterprise.storage.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Strategy implementation generating object keys under:
 *   {category}/{year}/{month}/yyyy-MM-dd-HHmmss-SSS_{sanitized_filename}
 *
 * Adheres to the Single Responsibility Principle (SRP).
 */
@Slf4j
@Component
public class TimestampedObjectKeyGenerator implements ObjectKeyGenerator {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss-SSS");

    @Override
    public String generateKey(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("Original filename cannot be null or blank");
        }

        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(TIMESTAMP_FORMATTER);

        // Sanitize the filename: replace characters that are not alphanumeric, dot, underscore, or hyphen
        String safeName = originalFilename.replaceAll("[^a-zA-Z0-9._\\-]", "_");

        // Determine directory prefix dynamically based on the file extension
        String folder = getFolderPrefix(originalFilename);

        String objectKey = String.format("%s/%d/%02d/%s_%s",
            folder, now.getYear(), now.getMonthValue(), timestamp, safeName);

        log.debug("Generated object key: '{}' from original: '{}'", objectKey, originalFilename);
        return objectKey;
    }

    private String getFolderPrefix(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1 || lastDot == filename.length() - 1) {
            return "files";
        }
        String extension = filename.substring(lastDot + 1).toLowerCase();
        return switch (extension) {
            case "zip", "tar", "gz", "rar", "7z" -> "archives";
            case "pdf" -> "pdfs";
            case "png", "jpg", "jpeg", "gif", "svg", "webp" -> "images";
            case "json", "xml", "yaml", "yml", "properties", "conf" -> "configs";
            case "txt", "csv", "tsv", "log", "md" -> "documents";
            default -> "files";
        };
    }
}
