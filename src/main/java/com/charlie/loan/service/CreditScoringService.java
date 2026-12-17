package com.charlie.loan.service;

import com.charlie.loan.model.Applicant;
import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.rule.ScoringPolicy;

import java.math.BigDecimal;

/** 0–100 分信用評分：DTI 30 + 收入 20 + 年資 20 + 違約 20 + 年齡 10。 */
public final class CreditScoringService {
    private final ApplicationValidator validator = new ApplicationValidator();
    private final DebtRatioCalculator debtRatioCalculator = new DebtRatioCalculator();

    public int score(Applicant applicant) {
        validator.validateApplicant(applicant);
        BigDecimal dti = debtRatioCalculator.calculate(applicant.monthlyDebt(), applicant.monthlyIncome());
        return score(applicant, dti);
    }

    public int score(Applicant applicant, BigDecimal dti) {
        validator.validateApplicant(applicant);
        if (dti == null || dti.signum() < 0) {
            throw new InvalidApplicationException("DTI 不可為空或負數");
        }
        int total = ScoringPolicy.dtiPoints(dti)
                + ScoringPolicy.incomePoints(applicant.monthlyIncome())
                + ScoringPolicy.employmentPoints(applicant.employmentYears())
                + ScoringPolicy.defaultPoints(applicant.defaultCount())
                + ScoringPolicy.agePoints(applicant.age());
        return Math.max(0, Math.min(100, total));
    }
}
