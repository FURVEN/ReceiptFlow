package com.receiptflow.backend.ocr;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record OcrTaskResult(
        @JsonProperty("merchant_name") String merchantName,
        @JsonProperty("total_amount") BigDecimal totalAmount,
        @JsonProperty("transaction_date") LocalDate transactionDate,
        @JsonProperty("raw_payload") Map<String, Object> rawPayload
) {
}
