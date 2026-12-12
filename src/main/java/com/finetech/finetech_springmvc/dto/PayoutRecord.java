package com.finetech.finetech_springmvc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PayoutRecord {
    private Long payoutId;
    private String claimId;
    private String claimantNric;
    private Long walletId;
    private BigDecimal amount;
    private String status;
    private String createdBy;
    private String approvedBy;
    private Long batchId;
    private String remarks;
    private LocalDate settlementDate;
    private LocalDateTime createdAt;
    private LocalDateTime disbursedAt;

    public boolean isHighValue() {
        return amount != null && amount.compareTo(new BigDecimal("10000.00")) > 0;
    }

    public boolean canBeCancelled() {
        return "PENDING_APPROVAL".equals(status);
    }

    public Long getPayoutId() { return payoutId; }
    public void setPayoutId(Long payoutId) { this.payoutId = payoutId; }
    public String getClaimId() { return claimId; }
    public void setClaimId(String claimId) { this.claimId = claimId; }
    public String getClaimantNric() { return claimantNric; }
    public void setClaimantNric(String claimantNric) { this.claimantNric = claimantNric; }
    public Long getWalletId() { return walletId; }
    public void setWalletId(Long walletId) { this.walletId = walletId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public LocalDate getSettlementDate() { return settlementDate; }
    public void setSettlementDate(LocalDate settlementDate) { this.settlementDate = settlementDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getDisbursedAt() { return disbursedAt; }
    public void setDisbursedAt(LocalDateTime disbursedAt) { this.disbursedAt = disbursedAt; }
}