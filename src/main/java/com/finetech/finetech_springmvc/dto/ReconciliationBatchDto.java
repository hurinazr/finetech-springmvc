package com.finetech.finetech_springmvc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReconciliationBatchDto {
    private Long batchId;
    private LocalDate settlementDate;
    private BigDecimal ledgerTotal;
    private BigDecimal walletTotal;
    private BigDecimal varianceAmount;
    private String status;
    private String reconciledBy;
    private LocalDateTime reconciledAt;

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }
    public LocalDate getSettlementDate() { return settlementDate; }
    public void setSettlementDate(LocalDate settlementDate) { this.settlementDate = settlementDate; }
    public BigDecimal getLedgerTotal() { return ledgerTotal; }
    public void setLedgerTotal(BigDecimal ledgerTotal) { this.ledgerTotal = ledgerTotal; }
    public BigDecimal getWalletTotal() { return walletTotal; }
    public void setWalletTotal(BigDecimal walletTotal) { this.walletTotal = walletTotal; }
    public BigDecimal getVarianceAmount() { return varianceAmount; }
    public void setVarianceAmount(BigDecimal varianceAmount) { this.varianceAmount = varianceAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReconciledBy() { return reconciledBy; }
    public void setReconciledBy(String reconciledBy) { this.reconciledBy = reconciledBy; }
    public LocalDateTime getReconciledAt() { return reconciledAt; }
    public void setReconciledAt(LocalDateTime reconciledAt) { this.reconciledAt = reconciledAt; }
}