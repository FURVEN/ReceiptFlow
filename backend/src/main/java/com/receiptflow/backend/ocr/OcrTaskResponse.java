package com.receiptflow.backend.ocr;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OcrTaskResponse(
        @JsonProperty("task_id") String taskId
) {
}
