package com.finetech.finetech_springmvc.dto;

import java.math.BigDecimal;

public class TakafulProduct {
    private Long productId;
    private String productCode;
    private String productName;
    private String coverageType;
    private BigDecimal minPremium;
    private Integer tenureMonths;
    private Boolean isActive;

    public TakafulProduct(Long productId, String productCode, String productName, String coverageType, BigDecimal minPremium, Integer tenureMonths, Boolean isActive) {
        this.productId = productId;
        this.productCode = productCode;
        this.productName = productName;
        this.coverageType = coverageType;
        this.minPremium = minPremium;
        this.tenureMonths = tenureMonths;
        this.isActive = isActive;
    }

    public Long getProductId() { return productId; }
    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public String getCoverageType() { return coverageType; }
    public BigDecimal getMinPremium() { return minPremium; }
    public Integer getTenureMonths() { return tenureMonths; }
    public Boolean getIsActive() { return isActive; }
}