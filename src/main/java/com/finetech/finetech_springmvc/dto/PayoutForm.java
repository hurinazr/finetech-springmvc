package com.finetech.finetech_springmvc.dto;

import java.math.BigDecimal;

public class PayoutForm {
    private String claimId;
    private String claimantNric;
    private Long walletId;
    private BigDecimal amount;
    private String remarks;

    public String getClaimId() { return claimId; }
    public void setClaimId(String claimId) { this.claimId = claimId; }
    public String getClaimantNric() { return claimantNric; }
    public void setClaimantNric(String claimantNric) { this.claimantNric = claimantNric; }
    public Long getWalletId() { return walletId; }
    public void setWalletId(Long walletId) { this.walletId = walletId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}