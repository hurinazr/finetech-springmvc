package com.finetech.finetech_springmvc.dto;

import java.time.LocalDateTime;

public class FraudAlert {
    private Long alertId;
    private String ruleCode;
    private String ruleName;
    private WalletTransaction transaction;
    private String customerName;
    private Integer riskScore;
    private String deviceFingerprint;
    private String status; // Pending Review, Confirmed Fraud, False Positive
    private String officerRemarks;
    private LocalDateTime detectedAt;
    private LocalDateTime resolvedAt;

    public FraudAlert(Long alertId, String ruleCode, String ruleName, WalletTransaction transaction, String customerName, Integer riskScore, String deviceFingerprint, String status, LocalDateTime detectedAt) {
        this.alertId = alertId;
        this.ruleCode = ruleCode;
        this.ruleName = ruleName;
        this.transaction = transaction;
        this.customerName = customerName;
        this.riskScore = riskScore;
        this.deviceFingerprint = deviceFingerprint;
        this.status = status;
        this.detectedAt = detectedAt;
    }

    public Long getAlertId() { return alertId; }
    public String getRuleCode() { return ruleCode; }
    public String getRuleName() { return ruleName; }
    public WalletTransaction getTransaction() { return transaction; }
    public String getCustomerName() { return customerName; }
    public Integer getRiskScore() { return riskScore; }
    public String getDeviceFingerprint() { return deviceFingerprint; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOfficerRemarks() { return officerRemarks; }
    public void setOfficerRemarks(String officerRemarks) { this.officerRemarks = officerRemarks; }
    public LocalDateTime getDetectedAt() { return detectedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
}
