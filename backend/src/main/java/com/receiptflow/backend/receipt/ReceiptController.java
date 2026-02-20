package com.receiptflow.backend.receipt;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/receipts")
public class ReceiptController {
    private final ReceiptService receiptService;

    public ReceiptController(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceiptResponse upload(@RequestParam("file") MultipartFile file) {
        return ReceiptResponse.from(receiptService.upload(file));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReceiptResponse createManual(@Valid @RequestBody ReceiptRequest request) {
        return ReceiptResponse.from(receiptService.createManual(request));
    }

    @PostMapping("/{id}/confirm")
    public ReceiptResponse confirm(@PathVariable Long id, @Valid @RequestBody ConfirmReceiptRequest request) {
        return ReceiptResponse.from(receiptService.confirm(id, request));
    }

    @GetMapping
    public List<ReceiptResponse> list() {
        return receiptService.getAll().stream()
                .map(ReceiptResponse::from)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ReceiptResponse get(@PathVariable Long id) {
        return receiptService.getById(id)
                .map(ReceiptResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Receipt not found"));
    }
}
