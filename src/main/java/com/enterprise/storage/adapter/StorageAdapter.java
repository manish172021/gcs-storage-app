package com.enterprise.storage.adapter;

import java.nio.file.Path;

/**
 * Storage Adapter Interface (Dependency Inversion Principle).
 *
 * Defines contract for file uploads and downloads, decoupled from specific provider implementations.
 */
public interface StorageAdapter {

    /**
     * Uploads content bytes to the storage bucket.
     *
     * @param objectKey   unique target object key
     * @param content     file bytes
     * @param contentType MIME type of the file
     */
    void upload(String objectKey, byte[] content, String contentType);

    /**
     * Downloads all files from the storage bucket to outputDir.
     *
     * @param outputDir target local folder
     * @return count of successfully downloaded files
     */
    int downloadAll(Path outputDir);
}
