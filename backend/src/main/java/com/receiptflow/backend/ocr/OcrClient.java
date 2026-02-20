package com.receiptflow.backend.ocr;

import com.receiptflow.backend.config.OcrProperties;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class OcrClient {
    private final RestTemplate restTemplate;
    private final OcrProperties properties;

    public OcrClient(OcrProperties properties) {
        this.restTemplate = new RestTemplate();
        this.properties = properties;
    }

    public String submit(String imageUrl) {
        String url = properties.getAiServiceBaseUrl() + "/ocr";
        ResponseEntity<OcrTaskResponse> response = restTemplate.postForEntity(
                url,
                Map.of("image_url", imageUrl),
                OcrTaskResponse.class
        );
        if (response.getBody() == null) {
            throw new IllegalStateException("OCR task response empty");
        }
        return response.getBody().taskId();
    }

    public OcrTaskStatus poll(String taskId) {
        String url = properties.getAiServiceBaseUrl() + "/ocr/" + taskId;
        ResponseEntity<OcrTaskStatus> response = restTemplate.getForEntity(url, OcrTaskStatus.class);
        if (response.getBody() == null) {
            throw new IllegalStateException("OCR status response empty");
        }
        return response.getBody();
    }
}
