package com.receiptflow.backend.closing;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ClosingPeriodRequest(
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {
}
