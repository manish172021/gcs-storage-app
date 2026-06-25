package com.enterprise.storage.validation;

import java.nio.file.Path;

/**
 * Strategy interface for file validation prior to storage operations.
 * Adheres to the Single Responsibility Principle (SRP), Open/Closed Principle (OCP),
 * and Dependency Inversion Principle (DIP).
 */
public interface FileValidator {

    /**
     * Checks if this validator supports the given filename.
     *
     * @param filename the name of the file to check
     * @return true if supported, false otherwise
     */
    boolean supports(String filename);

    /**
     * Validates the file at the specified path.
     * Throws a {@link com.enterprise.storage.exception.FileValidationException} if validation fails.
     *
     * @param filePath path to the local file to validate
     */
    void validate(Path filePath);

    /**
     * Resolves the appropriate Content-Type/MIME type for the validated file.
     *
     * @param filePath path to the local file
     * @return the Content-Type string (e.g. "application/zip")
     */
    String getContentType(Path filePath);
}
