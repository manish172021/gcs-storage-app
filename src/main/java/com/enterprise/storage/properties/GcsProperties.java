package com.enterprise.storage.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * GCS configuration — bound from Spring properties.
 *
 * Source priority (highest → lowest):
 *  1. HashiCorp Vault: secret/gcs-storage-app/{profile}
 *  2. Environment variables (GCS_PROJECT_ID, GCS_BUCKET_NAME, etc.)
 *  3. application-{profile}.yml fallback values
 */
@Data
@ConfigurationProperties(prefix = "gcs")
public class GcsProperties {

    /** GCP project ID */
    private String projectId;

    /** GCS bucket name */
    private String bucketName;

    /**
     * Optional custom endpoint for local GCS emulator (fake-gcs-server).
     * Leave blank for real GCS.
     */
    private String endpoint;

    private Credentials credentials = new Credentials();
    private Upload      upload      = new Upload();

    @Data
    public static class Credentials {
        /**
         * Base64-encoded service account JSON.
         * Populated from Vault for local/dev.
         * Leave empty → uses Application Default Credentials (ADC).
         */
        private String encodedKey;

        /**
         * Set true to explicitly use ADC (Workload Identity).
         * Recommended for prod on GKE.
         */
        private boolean useApplicationDefault = false;
    }

    @Data
    public static class Upload {
        /** Max ZIP size in bytes. Default 500 MB. */
        private long maxSizeBytes = 500L * 1024 * 1024;
    }
}
