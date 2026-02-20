package com.receiptflow.backend.closing;

import java.time.LocalDate;

public record ClosingPeriodResponse(
        Long id,
        LocalDate startDate,
        LocalDate endDate,
        boolean locked
) {
    public static ClosingPeriodResponse from(ClosingPeriod period) {
        return new ClosingPeriodResponse(
                period.getId(),
                period.getStartDate(),
                period.getEndDate(),
                period.isLocked()
        );
    }
}
