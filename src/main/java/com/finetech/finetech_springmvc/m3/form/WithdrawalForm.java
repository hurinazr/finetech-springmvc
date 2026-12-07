package com.finetech.finetech_springmvc.m3.form;

import java.math.BigDecimal;

public class WithdrawalForm {
    private Long bankAccountId;
    private BigDecimal amount;
    private String otpCode;

    public Long getBankAccountId() { return bankAccountId; }
    public void setBankAccountId(Long bankAccountId) { this.bankAccountId = bankAccountId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getOtpCode() { return otpCode; }
    public void setOtpCode(String otpCode) { this.otpCode = otpCode; }
}