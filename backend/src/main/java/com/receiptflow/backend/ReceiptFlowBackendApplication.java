package com.receiptflow.backend;

import com.receiptflow.backend.config.OcrProperties;
import com.receiptflow.backend.config.StorageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableConfigurationProperties({StorageProperties.class, OcrProperties.class})
public class ReceiptFlowBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReceiptFlowBackendApplication.class, args);
    }
}
