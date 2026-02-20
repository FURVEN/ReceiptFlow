package com.receiptflow.backend.receipt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ConfirmReceiptRequest(
        @NotBlank String merchantName,
        @NotNull BigDecimal totalAmount,
        @NotNull LocalDate transactionDate,
        @NotBlank String category
) {
}
