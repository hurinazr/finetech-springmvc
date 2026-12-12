package com.finetech.finetech_springmvc.dto;

import java.math.BigDecimal;

public class ReinvestmentForm {
    private Long productId;
    private BigDecimal contributionAmount;
    private String beneficiaryName;
    private String beneficiaryNric;
    private boolean declarationAccepted;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public BigDecimal getContributionAmount() { return contributionAmount; }
    public void setContributionAmount(BigDecimal contributionAmount) { this.contributionAmount = contributionAmount; }
    public String getBeneficiaryName() { return beneficiaryName; }
    public void setBeneficiaryName(String beneficiaryName) { this.beneficiaryName = beneficiaryName; }
    public String getBeneficiaryNric() { return beneficiaryNric; }
    public void setBeneficiaryNric(String beneficiaryNric) { this.beneficiaryNric = beneficiaryNric; }
    public boolean isDeclarationAccepted() { return declarationAccepted; }
    public void setDeclarationAccepted(boolean declarationAccepted) { this.declarationAccepted = declarationAccepted; }
}