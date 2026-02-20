package com.receiptflow.backend.voucher;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoucherDraftRepository extends JpaRepository<VoucherDraft, Long> {
    Optional<VoucherDraft> findByReceiptId(Long receiptId);
}
