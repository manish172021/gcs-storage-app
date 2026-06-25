package com.enterprise.storage.exception;

/**
 * Thrown when a file fails validation criteria before storage operations.
 * Adheres to the Open/Closed Principle (OCP) by replacing format-specific exceptions.
 */
public class FileValidationException extends StorageException {

    public FileValidationException(String reason) {
        super(reason, "FILE_VALIDATION_FAILURE");
    }
}
