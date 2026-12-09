package com.finetech.finetech_springmvc.m3.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WithdrawalRequest {
    private Long withdrawalId;
    private String referenceId;
    private String customerName;
    private String bankSummary;
    private BigDecimal amount;
    private String status; // Pending Review, Approved, Processing, Completed, Cancelled, Rejected
    private String officerComment;
    private LocalDateTime createdAt;

    public WithdrawalRequest(Long withdrawalId, String referenceId, String customerName, String bankSummary, BigDecimal amount, String status, LocalDateTime createdAt) {
        this.withdrawalId = withdrawalId;
        this.referenceId = referenceId;
        this.customerName = customerName;
        this.bankSummary = bankSummary;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getWithdrawalId() { return withdrawalId; }
    public String getReferenceId() { return referenceId; }
    public String getCustomerName() { return customerName; }
    public String getBankSummary() { return bankSummary; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOfficerComment() { return officerComment; }
    public void setOfficerComment(String officerComment) { this.officerComment = officerComment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}