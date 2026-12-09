package com.finetech.finetech_springmvc.m3.model;

import java.math.BigDecimal;

public class Wallet {
    private Long walletId;
    private Long customerId;
    private BigDecimal availableBalance;
    private BigDecimal heldBalance;

    public Wallet(Long walletId, Long customerId, BigDecimal availableBalance, BigDecimal heldBalance) {
        this.walletId = walletId;
        this.customerId = customerId;
        this.availableBalance = availableBalance;
        this.heldBalance = heldBalance;
    }

    public Long getWalletId() { return walletId; }
    public Long getCustomerId() { return customerId; }
    public BigDecimal getAvailableBalance() { return availableBalance; }
    public void setAvailableBalance(BigDecimal availableBalance) { this.availableBalance = availableBalance; }
    public BigDecimal getHeldBalance() { return heldBalance; }
    public void setHeldBalance(BigDecimal heldBalance) { this.heldBalance = heldBalance; }
}