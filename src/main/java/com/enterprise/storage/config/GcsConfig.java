package com.enterprise.storage.config;

import com.enterprise.storage.gcs.GcsClientFactory;
import com.enterprise.storage.properties.GcsProperties;
import com.google.cloud.storage.Storage;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the {@link Storage} singleton bean via {@link GcsClientFactory}.
 */
@Configuration
@EnableConfigurationProperties(GcsProperties.class)
public class GcsConfig {

    @Bean
    public Storage googleCloudStorage(GcsClientFactory factory) {
        return factory.create();
    }
}
