package com.receiptflow.backend.voucher;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vouchers")
public class VoucherDraftController {
    private final VoucherDraftService voucherDraftService;

    public VoucherDraftController(VoucherDraftService voucherDraftService) {
        this.voucherDraftService = voucherDraftService;
    }

    @GetMapping
    public List<VoucherDraftResponse> list() {
        return voucherDraftService.getAll().stream()
                .map(VoucherDraftResponse::from)
                .collect(Collectors.toList());
    }

    @PatchMapping("/{id}")
    public VoucherDraftResponse update(@PathVariable Long id, @Valid @RequestBody VoucherDraftRequest request) {
        return VoucherDraftResponse.from(voucherDraftService.update(id, request));
    }

    @PostMapping("/{id}/confirm")
    @ResponseStatus(HttpStatus.OK)
    public VoucherDraftResponse confirm(@PathVariable Long id) {
        return VoucherDraftResponse.from(voucherDraftService.confirm(id));
    }
}
