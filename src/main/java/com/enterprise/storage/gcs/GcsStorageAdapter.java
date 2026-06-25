package com.enterprise.storage.gcs;

import com.enterprise.storage.adapter.StorageAdapter;
import com.enterprise.storage.exception.StorageException;
import com.enterprise.storage.properties.GcsProperties;
import com.google.cloud.ReadChannel;
import com.google.cloud.storage.*;
import com.google.api.gax.paging.Page;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Adapter Pattern: the ONLY class in the codebase that directly calls the GCS SDK.
 *
 * If you ever switch to S3, MinIO, or Azure Blob — replace only this class.
 *
 * Every GCS operation is protected by:
 *   - {@link Retry}          → 3 attempts with exponential backoff
 *   - {@link CircuitBreaker} → opens after repeated failures (returns 503 equivalent)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GcsStorageAdapter implements StorageAdapter {

    private final Storage        storage;
    private final GcsProperties  props;

    // ── Upload ─────────────────────────────────────────────────────────────

    /**
     * Uploads bytes to GCS under the given object key.
     *
     * @param objectKey   path within the bucket (e.g., "zips/2026/06/uuid_file.zip")
     * @param content     raw file bytes
     * @param contentType MIME type (e.g., "application/zip")
     */
    @Retry(name = "gcs")
    @CircuitBreaker(name = "gcs", fallbackMethod = "uploadFallback")
    public void upload(String objectKey, byte[] content, String contentType) {
        log.info("GCS upload → bucket='{}' key='{}' size={} bytes",
            props.getBucketName(), objectKey, content.length);

        BlobId   blobId   = BlobId.of(props.getBucketName(), objectKey);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setContentType(contentType).build();

        try {
            storage.create(blobInfo, content);
            log.info("GCS upload complete: '{}'", objectKey);
        } catch (Exception e) {
            throw new StorageException(
                "Failed to upload to GCS: " + e.getMessage(),
                e, "GCS_UPLOAD_FAILURE");
        }
    }

    // ── Download All ───────────────────────────────────────────────────────

    /**
     * Downloads EVERY file in the bucket to {@code outputDir}.
     *
     * GCS object key path is mirrored on disk:
     *   key  "zips/2026/06/uuid.zip" → outputDir/zips/2026/06/uuid.zip
     *
     * @param outputDir local directory to write files into
     * @return number of files successfully downloaded
     */
    @Retry(name = "gcs")
    @CircuitBreaker(name = "gcs", fallbackMethod = "downloadAllFallback")
    public int downloadAll(Path outputDir) {
        log.info("GCS download-all ← bucket='{}' → local='{}'",
            props.getBucketName(), outputDir);

        // List all blobs in the bucket (no prefix filter = entire bucket)
        Page<Blob> page = storage.list(props.getBucketName());

        int count = 0;
        for (Blob blob : page.iterateAll()) {
            if (blob.getSize() == 0) {
                // Skip directory placeholders (GCS "folders" are zero-byte blobs)
                log.debug("Skipping directory placeholder: '{}'", blob.getName());
                continue;
            }
            downloadBlob(blob, outputDir);
            count++;
        }

        log.info("Downloaded {} file(s) from bucket '{}'", count, props.getBucketName());
        return count;
    }

    // ── Private helpers ────────────────────────────────────────────────────

    /**
     * Streams a single blob to a local file.
     * Creates intermediate directories automatically.
     */
    private void downloadBlob(Blob blob, Path outputDir) {
        // Build local path — mirrors GCS key structure
        Path localFile = outputDir.resolve(blob.getName()).normalize();

        // Guard against path traversal
        if (!localFile.startsWith(outputDir)) {
            log.warn("Skipping blob '{}' — path traversal detected.", blob.getName());
            return;
        }

        try {
            // Create parent directories (e.g., downloads/zips/2026/06/)
            Files.createDirectories(localFile.getParent());

            // Stream from GCS → local file
            try (ReadChannel reader = blob.reader();
                 InputStream  stream = Channels.newInputStream(reader)) {

                Files.copy(stream, localFile, StandardCopyOption.REPLACE_EXISTING);
                System.out.printf("  ✓ %s  (%,d bytes)%n", blob.getName(), blob.getSize());
                log.debug("Saved '{}' → '{}'", blob.getName(), localFile);
            }
        } catch (IOException e) {
            System.err.printf("  ✗ Failed to download '%s': %s%n", blob.getName(), e.getMessage());
            log.error("Failed to download blob '{}': {}", blob.getName(), e.getMessage());
        }
    }

    // ── Circuit-breaker fallbacks ──────────────────────────────────────────

    public void uploadFallback(String objectKey, byte[] content, String contentType, Throwable ex) {
        log.error("Circuit OPEN — upload fallback for '{}': {}", objectKey, ex.getMessage());
        throw new StorageException(
            "GCS is temporarily unavailable. Upload failed — please retry later.",
            ex, "GCS_CIRCUIT_OPEN");
    }

    public int downloadAllFallback(Path outputDir, Throwable ex) {
        log.error("Circuit OPEN — downloadAll fallback: {}", ex.getMessage());
        throw new StorageException(
            "GCS is temporarily unavailable. Download failed — please retry later.",
            ex, "GCS_CIRCUIT_OPEN");
    }
}
