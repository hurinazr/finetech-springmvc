package com.finetech.finetech_springmvc.dto;

public class FraudReviewForm {
    private Long alertId;
    private String decision; // CONFIRM_FRAUD or DISMISS_FALSE_POSITIVE
    private String officerRemarks;

    public Long getAlertId() { return alertId; }
    public void setAlertId(Long alertId) { this.alertId = alertId; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getOfficerRemarks() { return officerRemarks; }
    public void setOfficerRemarks(String officerRemarks) { this.officerRemarks = officerRemarks; }
}