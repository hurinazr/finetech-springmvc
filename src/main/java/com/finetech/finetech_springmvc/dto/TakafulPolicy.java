package com.finetech.finetech_springmvc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TakafulPolicy {
    private Long policyId;
    private String certificateNo;
    private String customerName;
    private TakafulProduct product;
    private String transactionRef;
    private BigDecimal premiumAmount;
    private String beneficiaryName;
    private String beneficiaryNric;
    private String status; // Active, Pending Approval, Pending Cancellation, Terminated
    private LocalDate expiryDate;
    private LocalDateTime createdAt;

    public TakafulPolicy(Long policyId, String certificateNo, String customerName, TakafulProduct product, String transactionRef, BigDecimal premiumAmount, String beneficiaryName, String beneficiaryNric, String status, LocalDate expiryDate, LocalDateTime createdAt) {
        this.policyId = policyId;
        this.certificateNo = certificateNo;
        this.customerName = customerName;
        this.product = product;
        this.transactionRef = transactionRef;
        this.premiumAmount = premiumAmount;
        this.beneficiaryName = beneficiaryName;
        this.beneficiaryNric = beneficiaryNric;
        this.status = status;
        this.expiryDate = expiryDate;
        this.createdAt = createdAt;
    }

    public Long getPolicyId() { return policyId; }
    public String getCertificateNo() { return certificateNo; }
    public String getCustomerName() { return customerName; }
    public TakafulProduct getProduct() { return product; }
    public String getTransactionRef() { return transactionRef; }
    public BigDecimal getPremiumAmount() { return premiumAmount; }
    public String getBeneficiaryName() { return beneficiaryName; }
    public String getBeneficiaryNric() { return beneficiaryNric; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}