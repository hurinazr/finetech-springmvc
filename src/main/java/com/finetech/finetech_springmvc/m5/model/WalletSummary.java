package com.finetech.finetech_springmvc.m5.model;

import java.math.BigDecimal;

public class WalletSummary {
    private Long walletId;
    private BigDecimal availableBalance;
    private BigDecimal heldBalance;

    public WalletSummary(Long walletId, BigDecimal availableBalance, BigDecimal heldBalance) {
        this.walletId = walletId;
        this.availableBalance = availableBalance;
        this.heldBalance = heldBalance;
    }

    public Long getWalletId() { return walletId; }
    public BigDecimal getAvailableBalance() { return availableBalance; }
    public BigDecimal getHeldBalance() { return heldBalance; }
}