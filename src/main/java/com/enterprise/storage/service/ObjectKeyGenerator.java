package com.enterprise.storage.service;

/**
 * Strategy interface for generating structured object keys for storage backends.
 * Adheres to the Single Responsibility Principle (SRP) and Dependency Inversion Principle (DIP).
 */
public interface ObjectKeyGenerator {

    /**
     * Generates a structured key based on the original filename.
     *
     * @param originalFilename the original name of the local file
     * @return the formatted storage object key
     */
    String generateKey(String originalFilename);
}
