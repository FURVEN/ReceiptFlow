package com.receiptflow.backend.voucher;

import java.math.BigDecimal;

public record VoucherDraftResponse(
        Long id,
        Long receiptId,
        VoucherStatus status,
        String title,
        BigDecimal amount,
        String notes
) {
    public static VoucherDraftResponse from(VoucherDraft draft) {
        return new VoucherDraftResponse(
                draft.getId(),
                draft.getReceipt().getId(),
                draft.getStatus(),
                draft.getTitle(),
                draft.getAmount(),
                draft.getNotes()
        );
    }
}
