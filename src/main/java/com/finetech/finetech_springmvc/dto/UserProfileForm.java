package com.finetech.finetech_springmvc.dto;

public class UserProfileForm {
    private String fullName = "Ali bin Abu";
    private String nricNumber = "050607081001";
    private String email = "ali@gmail.com";
    private String phoneNumber = "0123456789";
    private String accountStatus = "ACTIVE";

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getNricNumber() { return nricNumber; }
    public void setNricNumber(String nricNumber) { this.nricNumber = nricNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
}