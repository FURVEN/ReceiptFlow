package com.receiptflow.backend.export;

import com.receiptflow.backend.closing.ClosingPeriod;
import com.receiptflow.backend.closing.ClosingPeriodRepository;
import com.receiptflow.backend.receipt.Receipt;
import com.receiptflow.backend.receipt.ReceiptRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ExportService {
    private final ReceiptRepository receiptRepository;
    private final ClosingPeriodRepository closingPeriodRepository;

    public ExportService(ReceiptRepository receiptRepository, ClosingPeriodRepository closingPeriodRepository) {
        this.receiptRepository = receiptRepository;
        this.closingPeriodRepository = closingPeriodRepository;
    }

    public byte[] exportCsv(Long closingPeriodId) {
        ClosingPeriod period = closingPeriodRepository.findById(closingPeriodId)
                .orElseThrow(() -> new IllegalArgumentException("Closing period not found"));
        List<Receipt> receipts = receiptRepository.findByTransactionDateBetween(
                period.getStartDate(),
                period.getEndDate()
        );
        StringBuilder builder = new StringBuilder();
        builder.append("id,merchantName,totalAmount,transactionDate,category\n");
        for (Receipt receipt : receipts) {
            builder.append(receipt.getId()).append(",")
                    .append(safe(receipt.getMerchantName())).append(",")
                    .append(safe(receipt.getTotalAmount())).append(",")
                    .append(safe(receipt.getTransactionDate())).append(",")
                    .append(safe(receipt.getCategory())).append("\n");
        }
        return builder.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String safe(Object value) {
        return value == null ? "" : value.toString().replace(",", " ");
    }
}
