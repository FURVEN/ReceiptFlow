package com.receiptflow.backend.receipt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.receiptflow.backend.closing.ClosingPeriod;
import com.receiptflow.backend.closing.ClosingPeriodRepository;
import com.receiptflow.backend.config.OcrProperties;
import com.receiptflow.backend.ocr.OcrClient;
import com.receiptflow.backend.ocr.OcrTaskResult;
import com.receiptflow.backend.ocr.OcrTaskStatus;
import com.receiptflow.backend.storage.StorageService;
import com.receiptflow.backend.voucher.VoucherDraft;
import com.receiptflow.backend.voucher.VoucherDraftRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class ReceiptService {
    private final ReceiptRepository receiptRepository;
    private final StorageService storageService;
    private final OcrClient ocrClient;
    private final OcrProperties ocrProperties;
    private final VoucherDraftRepository voucherDraftRepository;
    private final ClosingPeriodRepository closingPeriodRepository;
    private final ObjectMapper objectMapper;

    public ReceiptService(
            ReceiptRepository receiptRepository,
            StorageService storageService,
            OcrClient ocrClient,
            OcrProperties ocrProperties,
            VoucherDraftRepository voucherDraftRepository,
            ClosingPeriodRepository closingPeriodRepository,
            ObjectMapper objectMapper
    ) {
        this.receiptRepository = receiptRepository;
        this.storageService = storageService;
        this.ocrClient = ocrClient;
        this.ocrProperties = ocrProperties;
        this.voucherDraftRepository = voucherDraftRepository;
        this.closingPeriodRepository = closingPeriodRepository;
        this.objectMapper = objectMapper;
    }

    public Receipt upload(MultipartFile file) {
        String imageUrl = storageService.store(file);
        Receipt receipt = new Receipt(imageUrl);
        Receipt saved = receiptRepository.save(receipt);
        runOcrAsync(saved.getId(), imageUrl);
        return saved;
    }

    public Receipt createManual(ReceiptRequest request) {
        Receipt receipt = new Receipt("manual");
        receipt.updateConfirmed(
                request.merchantName(),
                request.totalAmount(),
                request.transactionDate(),
                request.category()
        );
        receipt.markCompleted(new OcrResult(request.merchantName(), request.totalAmount(), request.transactionDate(), null));
        return receiptRepository.save(receipt);
    }

    @Transactional(readOnly = true)
    public List<Receipt> getAll() {
        return receiptRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Receipt> getById(Long id) {
        return receiptRepository.findById(id);
    }

    public Receipt confirm(Long id, ConfirmReceiptRequest request) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Receipt not found"));
        if (isLocked(receipt.getTransactionDate())) {
            throw new IllegalStateException("Receipt is locked by closing period");
        }
        receipt.updateConfirmed(
                request.merchantName(),
                request.totalAmount(),
                request.transactionDate(),
                request.category()
        );
        ensureDraft(receipt);
        return receipt;
    }

    @Async
    @Transactional
    public void runOcrAsync(Long receiptId, String imageUrl) {
        Receipt receipt = receiptRepository.findById(receiptId)
                .orElseThrow(() -> new IllegalArgumentException("Receipt not found"));
        String taskId = ocrClient.submit(imageUrl);
        receipt.markProcessing(taskId);
        for (int attempt = 0; attempt < ocrProperties.getPollMaxAttempts(); attempt++) {
            sleep(ocrProperties.getPollDelayMs());
            OcrTaskStatus status = ocrClient.poll(taskId);
            if ("SUCCESS".equalsIgnoreCase(status.status()) && status.result() != null) {
                OcrResult result = mapResult(status.result());
                receipt.markCompleted(result);
                ensureDraft(receipt);
                return;
            }
            if ("FAILURE".equalsIgnoreCase(status.status())) {
                receipt.markFailed(serialize(status));
                return;
            }
        }
    }

    private void ensureDraft(Receipt receipt) {
        voucherDraftRepository.findByReceiptId(receipt.getId())
                .or(() -> Optional.of(createDraft(receipt)));
    }

    private VoucherDraft createDraft(Receipt receipt) {
        String title = "영수증 비용";
        if (receipt.getCategory() != null) {
            title = receipt.getCategory() + " 지출";
        }
        if (receipt.getOcrMerchantName() != null) {
            title = receipt.getOcrMerchantName() + " 결의";
        }
        BigDecimal amount = receipt.getTotalAmount() != null ? receipt.getTotalAmount() : receipt.getOcrTotalAmount();
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }
        VoucherDraft draft = new VoucherDraft(receipt, title, amount);
        return voucherDraftRepository.save(draft);
    }

    private boolean isLocked(LocalDate date) {
        if (date == null) {
            return false;
        }
        return closingPeriodRepository
                .findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqual(date, date)
                .map(ClosingPeriod::isLocked)
                .orElse(false);
    }

    private OcrResult mapResult(OcrTaskResult result) {
        return new OcrResult(
                result.merchantName(),
                result.totalAmount(),
                result.transactionDate(),
                serialize(result)
        );
    }

    private String serialize(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            return "{\"error\":\"failed_to_serialize\"}";
        }
    }

    private void sleep(int delayMs) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
