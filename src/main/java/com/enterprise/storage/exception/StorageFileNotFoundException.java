package com.enterprise.storage.exception;

/** Thrown when a GCS object/file does not exist. */
public class StorageFileNotFoundException extends StorageException {
    public StorageFileNotFoundException(String objectKey) {
        super("File not found in GCS: " + objectKey, "FILE_NOT_FOUND");
    }
}
