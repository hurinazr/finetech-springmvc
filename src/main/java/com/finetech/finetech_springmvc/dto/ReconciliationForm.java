package com.finetech.finetech_springmvc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReconciliationForm {
    private LocalDate settlementDate;
    private BigDecimal reportedWalletTotal;
    private String officerNotes;

    public LocalDate getSettlementDate() { return settlementDate; }
    public void setSettlementDate(LocalDate settlementDate) { this.settlementDate = settlementDate; }
    public BigDecimal getReportedWalletTotal() { return reportedWalletTotal; }
    public void setReportedWalletTotal(BigDecimal reportedWalletTotal) { this.reportedWalletTotal = reportedWalletTotal; }
    public String getOfficerNotes() { return officerNotes; }
    public void setOfficerNotes(String officerNotes) { this.officerNotes = officerNotes; }
}