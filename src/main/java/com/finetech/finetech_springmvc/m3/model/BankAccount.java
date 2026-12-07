package com.finetech.finetech_springmvc.m3.model;

public class BankAccount {
    private Long bankAccountId;
    private String bankName;
    private String bankCode;
    private String maskedAccountNo;
    private String accountHolderName;
    private String verificationStatus;

    public BankAccount(Long bankAccountId, String bankName, String bankCode, String maskedAccountNo, String accountHolderName, String verificationStatus) {
        this.bankAccountId = bankAccountId;
        this.bankName = bankName;
        this.bankCode = bankCode;
        this.maskedAccountNo = maskedAccountNo;
        this.accountHolderName = accountHolderName;
        this.verificationStatus = verificationStatus;
    }

    public Long getBankAccountId() { return bankAccountId; }
    public String getBankName() { return bankName; }
    public String getBankCode() { return bankCode; }
    public String getMaskedAccountNo() { return maskedAccountNo; }
    public String getAccountHolderName() { return accountHolderName; }
    public String getVerificationStatus() { return verificationStatus; }
}