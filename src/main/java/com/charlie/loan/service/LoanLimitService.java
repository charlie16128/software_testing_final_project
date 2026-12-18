package com.charlie.loan.service;

import com.charlie.loan.rule.LoanPolicy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 最大貸款額度 = 月收入 × 評分倍數，上限 3,000,000，scale 2。 */
public final class LoanLimitService {

    public BigDecimal maxLimit(BigDecimal monthlyIncome, int score) {
        com.charlie.loan.model.RiskLevel.validateScore(score);
        if (monthlyIncome == null || monthlyIncome.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal limit = monthlyIncome
                .multiply(BigDecimal.valueOf(LoanPolicy.limitMultiplier(score)))
                .setScale(2, RoundingMode.HALF_UP);
        return limit.min(LoanPolicy.ABSOLUTE_LIMIT.setScale(2, RoundingMode.HALF_UP));
    }
}
