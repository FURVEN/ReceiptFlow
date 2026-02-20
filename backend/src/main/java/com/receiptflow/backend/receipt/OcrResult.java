package com.receiptflow.backend.receipt;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OcrResult(
        String merchantName,
        BigDecimal totalAmount,
        LocalDate transactionDate,
        String rawJson
) {
}
