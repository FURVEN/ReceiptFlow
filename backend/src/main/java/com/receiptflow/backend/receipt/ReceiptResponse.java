package com.receiptflow.backend.receipt;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceiptResponse(
        Long id,
        String imageUrl,
        OcrStatus ocrStatus,
        String ocrTaskId,
        String merchantName,
        BigDecimal totalAmount,
        LocalDate transactionDate,
        String category,
        String ocrMerchantName,
        BigDecimal ocrTotalAmount,
        LocalDate ocrTransactionDate,
        String ocrRawJson
) {
    public static ReceiptResponse from(Receipt receipt) {
        return new ReceiptResponse(
                receipt.getId(),
                receipt.getImageUrl(),
                receipt.getOcrStatus(),
                receipt.getOcrTaskId(),
                receipt.getMerchantName(),
                receipt.getTotalAmount(),
                receipt.getTransactionDate(),
                receipt.getCategory(),
                receipt.getOcrMerchantName(),
                receipt.getOcrTotalAmount(),
                receipt.getOcrTransactionDate(),
                receipt.getOcrRawJson()
        );
    }
}
