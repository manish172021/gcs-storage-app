package com.enterprise.storage.gcs;

import com.enterprise.storage.exception.StorageException;
import com.enterprise.storage.properties.GcsProperties;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

/**
 * Factory Pattern: creates the GCS {@link Storage} client.
 *
 * Credential strategy (evaluated in order):
 *  1. useApplicationDefault=true  → ADC (Workload Identity / gcloud auth)
 *  2. encodedKey present           → base64 Service Account JSON from Vault
 *  3. fallback                     → ADC (for local gcloud auth login)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GcsClientFactory {

    private final GcsProperties props;

    public Storage create() {
        log.info("Initialising GCS client [project={}, bucket={}]",
            props.getProjectId(), props.getBucketName());

        StorageOptions.Builder builder = StorageOptions.newBuilder()
            .setProjectId(props.getProjectId())
            .setCredentials(resolveCredentials());

        if (props.getEndpoint() != null && !props.getEndpoint().isBlank()) {
            log.warn("Using custom GCS endpoint '{}' — for local/test only!", props.getEndpoint());
            builder.setHost(props.getEndpoint());
        }

        return builder.build().getService();
    }

    private GoogleCredentials resolveCredentials() {
        GcsProperties.Credentials cred = props.getCredentials();

        String key = cred.getEncodedKey();
        if (key != null && !key.isBlank()) {
            log.info("Credentials: Explicit Service Account key (base64)");
            return loadServiceAccount(key);
        }

        if (cred.isUseApplicationDefault()) {
            log.info("Credentials: Application Default (ADC / Workload Identity)");
            return loadAdc();
        }

        log.info("Credentials: ADC fallback (no explicit key configured)");
        return loadAdc();
    }

    private GoogleCredentials loadAdc() {
        try {
            return GoogleCredentials.getApplicationDefault()
                .createScoped("https://www.googleapis.com/auth/cloud-platform");
        } catch (IOException e) {
            throw new StorageException(
                "Failed to load ADC. Run `gcloud auth application-default login` " +
                "or set GOOGLE_APPLICATION_CREDENTIALS.",
                e, "GCS_ADC_FAILURE");
        }
    }

    private GoogleCredentials loadServiceAccount(String base64Key) {
        try {
            byte[]      keyBytes = Base64.getDecoder().decode(base64Key);
            InputStream stream   = new ByteArrayInputStream(keyBytes);
            return ServiceAccountCredentials.fromStream(stream)
                .createScoped("https://www.googleapis.com/auth/cloud-platform");
        } catch (IllegalArgumentException e) {
            throw new StorageException("Vault key is not valid Base64.",
                e, "GCS_KEY_DECODE_FAILURE");
        } catch (IOException e) {
            throw new StorageException("Service account JSON is malformed.",
                e, "GCS_KEY_PARSE_FAILURE");
        }
    }
}
