package com.receiptflow.backend.storage;

import com.receiptflow.backend.config.StorageProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StorageConfigTest {
    private final StorageConfig config = new StorageConfig();

    @Test
    void localStorageDoesNotRequireS3Credentials() {
        assertInstanceOf(LocalStorageService.class, config.storageService(new StorageProperties()));
    }

    @Test
    void s3StorageRejectsMissingCredentials() {
        StorageProperties props = new StorageProperties();
        props.setType("s3");
        assertThrows(IllegalStateException.class, () -> config.storageService(props));
        props.getS3().setAccessKey(" ");
        props.getS3().setSecretKey(" ");
        assertThrows(IllegalStateException.class, () -> config.storageService(props));
    }
}
