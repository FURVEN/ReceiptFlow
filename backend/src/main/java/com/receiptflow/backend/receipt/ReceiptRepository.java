package com.receiptflow.backend.receipt;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    List<Receipt> findByTransactionDateBetween(LocalDate startDate, LocalDate endDate);
}
