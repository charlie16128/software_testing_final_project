package com.charlie.loan.model;

import java.math.BigDecimal;
import java.util.List;

/** 審核決策結果。 */
public record LoanDecision(
        ApplicationStatus status,
        int creditScore,
        RiskLevel riskLevel,
        BigDecimal debtToIncomeRatio,
        BigDecimal approvedAmount,
        BigDecimal annualInterestRate,
        BigDecimal monthlyPayment,
        BigDecimal totalInterest,
        List<String> reasons) {
    public LoanDecision {
        reasons = List.copyOf(reasons);
    }
}
