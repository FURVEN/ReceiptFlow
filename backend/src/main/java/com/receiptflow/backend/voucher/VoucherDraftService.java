package com.receiptflow.backend.voucher;

import com.receiptflow.backend.closing.ClosingPeriodRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VoucherDraftService {
    private final VoucherDraftRepository voucherDraftRepository;
    private final ClosingPeriodRepository closingPeriodRepository;

    public VoucherDraftService(VoucherDraftRepository voucherDraftRepository, ClosingPeriodRepository closingPeriodRepository) {
        this.voucherDraftRepository = voucherDraftRepository;
        this.closingPeriodRepository = closingPeriodRepository;
    }

    @Transactional(readOnly = true)
    public List<VoucherDraft> getAll() {
        return voucherDraftRepository.findAll();
    }

    public VoucherDraft update(Long id, VoucherDraftRequest request) {
        VoucherDraft draft = voucherDraftRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Draft not found"));
        if (isLocked()) {
            throw new IllegalStateException("Draft is locked by closing period");
        }
        draft.update(request.title(), request.amount(), request.notes());
        return draft;
    }

    public VoucherDraft confirm(Long id) {
        VoucherDraft draft = voucherDraftRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Draft not found"));
        if (isLocked()) {
            throw new IllegalStateException("Draft is locked by closing period");
        }
        draft.confirm();
        return draft;
    }

    private boolean isLocked() {
        LocalDate today = LocalDate.now();
        return closingPeriodRepository
                .findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqual(today, today)
                .map(com.receiptflow.backend.closing.ClosingPeriod::isLocked)
                .orElse(false);
    }
}
