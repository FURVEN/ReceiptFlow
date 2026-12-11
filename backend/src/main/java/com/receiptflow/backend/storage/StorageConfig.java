package com.receiptflow.backend.storage;

import com.receiptflow.backend.config.StorageProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StorageConfig {
    @Bean
    public StorageService storageService(StorageProperties properties) {
        if ("s3".equalsIgnoreCase(properties.getType())) {
            StorageProperties.S3 s3 = properties.getS3();
            if (s3.getAccessKey() == null || s3.getAccessKey().isBlank()
                    || s3.getSecretKey() == null || s3.getSecretKey().isBlank()) {
                throw new IllegalStateException("S3_ACCESS_KEY and S3_SECRET_KEY are required for S3 storage");
            }
            return new S3StorageService(
                    s3.getBucket(),
                    s3.getRegion(),
                    s3.getEndpoint(),
                    s3.getAccessKey(),
                    s3.getSecretKey()
            );
        }
        return new LocalStorageService(properties.getLocal().getBasePath());
    }
}
