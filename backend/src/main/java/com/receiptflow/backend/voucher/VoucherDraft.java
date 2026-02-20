package com.receiptflow.backend.voucher;

import com.receiptflow.backend.receipt.Receipt;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "voucher_drafts")
public class VoucherDraft {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "receipt_id", nullable = false)
    private Receipt receipt;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private VoucherStatus status = VoucherStatus.DRAFT;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private BigDecimal amount;

    private String notes;

    protected VoucherDraft() {
    }

    public VoucherDraft(Receipt receipt, String title, BigDecimal amount) {
        this.receipt = receipt;
        this.title = title;
        this.amount = amount;
        this.status = VoucherStatus.DRAFT;
    }

    public Long getId() {
        return id;
    }

    public Receipt getReceipt() {
        return receipt;
    }

    public VoucherStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getNotes() {
        return notes;
    }

    public void update(String title, BigDecimal amount, String notes) {
        this.title = title;
        this.amount = amount;
        this.notes = notes;
    }

    public void confirm() {
        this.status = VoucherStatus.CONFIRMED;
    }
}
