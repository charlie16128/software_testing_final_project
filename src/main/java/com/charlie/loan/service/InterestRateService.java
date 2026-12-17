package com.charlie.loan.service;

import com.charlie.loan.model.RiskLevel;

import java.math.BigDecimal;

/** 依風險等級決定年利率（教學模擬）。 */
public final class InterestRateService {

    public BigDecimal annualRate(RiskLevel riskLevel) {
        if (riskLevel == null) {
            throw new com.charlie.loan.exception.InvalidApplicationException("風險等級不可為空");
        }
        return switch (riskLevel) {
            case LOW -> new BigDecimal("0.035");
            case MEDIUM -> new BigDecimal("0.055");
            case HIGH -> new BigDecimal("0.085");
            case VERY_HIGH -> new BigDecimal("0.12");
        };
    }

    public BigDecimal annualRateForScore(int score) {
        return annualRate(RiskLevel.fromScore(score));
    }
}
