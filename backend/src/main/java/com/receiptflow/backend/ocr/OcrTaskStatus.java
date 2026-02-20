package com.receiptflow.backend.ocr;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OcrTaskStatus(
        @JsonProperty("task_id") String taskId,
        String status,
        OcrTaskResult result
) {
}
