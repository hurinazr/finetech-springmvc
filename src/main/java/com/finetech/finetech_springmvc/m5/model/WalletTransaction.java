package com.finetech.finetech_springmvc.m5.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WalletTransaction {
    private Long transactionId;
    private String referenceId;
    private String type; // Claim Payout, Dividend, Reinvestment, Withdrawal, Hold, Release
    private BigDecimal amount;
    private BigDecimal runningBalance;
    private String status; // Completed, Pending, Reversed
    private LocalDateTime createdAt;

    public WalletTransaction(Long transactionId, String referenceId, String type, BigDecimal amount, BigDecimal runningBalance, String status, LocalDateTime createdAt) {
        this.transactionId = transactionId;
        this.referenceId = referenceId;
        this.type = type;
        this.amount = amount;
        this.runningBalance = runningBalance;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getTransactionId() { return transactionId; }
    public String getReferenceId() { return referenceId; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getRunningBalance() { return runningBalance; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
