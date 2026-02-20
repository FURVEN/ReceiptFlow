package com.receiptflow.backend.voucher;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record VoucherDraftRequest(
        @NotBlank String title,
        @NotNull BigDecimal amount,
        String notes
) {
}
