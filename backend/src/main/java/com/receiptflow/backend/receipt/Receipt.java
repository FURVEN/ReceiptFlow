package com.receiptflow.backend.receipt;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "receipts")
public class Receipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String imageUrl;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OcrStatus ocrStatus;

    private String ocrTaskId;

    private String merchantName;

    private BigDecimal totalAmount;

    private LocalDate transactionDate;

    private String category;

    private String ocrMerchantName;

    private BigDecimal ocrTotalAmount;

    private LocalDate ocrTransactionDate;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String ocrRawJson;

    protected Receipt() {
    }

    public Receipt(String imageUrl) {
        this.imageUrl = imageUrl;
        this.ocrStatus = OcrStatus.PENDING;
    }

    public Long getId() {
        return id;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public OcrStatus getOcrStatus() {
        return ocrStatus;
    }

    public String getOcrTaskId() {
        return ocrTaskId;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public String getCategory() {
        return category;
    }

    public String getOcrMerchantName() {
        return ocrMerchantName;
    }

    public BigDecimal getOcrTotalAmount() {
        return ocrTotalAmount;
    }

    public LocalDate getOcrTransactionDate() {
        return ocrTransactionDate;
    }

    public String getOcrRawJson() {
        return ocrRawJson;
    }

    public void markProcessing(String taskId) {
        this.ocrStatus = OcrStatus.PROCESSING;
        this.ocrTaskId = taskId;
    }

    public void markCompleted(OcrResult result) {
        this.ocrStatus = OcrStatus.COMPLETED;
        this.ocrMerchantName = result.merchantName();
        this.ocrTotalAmount = result.totalAmount();
        this.ocrTransactionDate = result.transactionDate();
        this.ocrRawJson = result.rawJson();
    }

    public void markFailed(String rawJson) {
        this.ocrStatus = OcrStatus.FAILED;
        this.ocrRawJson = rawJson;
    }

    public void updateConfirmed(String merchantName, BigDecimal totalAmount, LocalDate transactionDate, String category) {
        this.merchantName = merchantName;
        this.totalAmount = totalAmount;
        this.transactionDate = transactionDate;
        this.category = category;
    }
}
