package com.charlie.loan.service;

import com.charlie.loan.model.Applicant;
import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.rule.LoanPolicy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 必要資格檢查。五個條件以 AND 組合，是 MC/DC 白箱測試對象：
 * 年齡、收入、DTI、年資、違約次數各自獨立影響結果。
 */
public final class LoanEligibilityService {

    private final ApplicationValidator validator = new ApplicationValidator();

    private void validate(Applicant applicant, BigDecimal dti) {
        validator.validateApplicant(applicant);
        if (dti == null || dti.signum() < 0) {
            throw new InvalidApplicationException("DTI 不可為空或負數");
        }
    }

    public boolean isEligible(Applicant applicant, BigDecimal dti) {
        validate(applicant, dti);
        boolean ageOk = applicant.age() >= LoanPolicy.ELIGIBLE_MIN_AGE
                && applicant.age() <= LoanPolicy.ELIGIBLE_MAX_AGE;
        boolean incomeOk = applicant.monthlyIncome().compareTo(LoanPolicy.ELIGIBLE_MIN_INCOME) >= 0;
        boolean dtiOk = dti.compareTo(LoanPolicy.MAX_DTI) <= 0;
        boolean employmentOk = applicant.employmentYears() >= LoanPolicy.MIN_EMPLOYMENT_YEARS;
        boolean defaultOk = applicant.defaultCount() <= LoanPolicy.MAX_DEFAULT_COUNT;
        return ageOk && incomeOk && dtiOk && employmentOk && defaultOk;
    }

    public List<String> failureReasons(Applicant applicant, BigDecimal dti) {
        validate(applicant, dti);
        List<String> reasons = new ArrayList<>();
        if (applicant.age() < LoanPolicy.ELIGIBLE_MIN_AGE || applicant.age() > LoanPolicy.ELIGIBLE_MAX_AGE) {
            reasons.add("年齡須介於 " + LoanPolicy.ELIGIBLE_MIN_AGE + "–" + LoanPolicy.ELIGIBLE_MAX_AGE);
        }
        if (applicant.monthlyIncome().compareTo(LoanPolicy.ELIGIBLE_MIN_INCOME) < 0) {
            reasons.add("月收入須至少 " + LoanPolicy.ELIGIBLE_MIN_INCOME);
        }
        if (dti.compareTo(LoanPolicy.MAX_DTI) > 0) {
            reasons.add("DTI 須不超過 " + LoanPolicy.MAX_DTI);
        }
        if (applicant.employmentYears() < LoanPolicy.MIN_EMPLOYMENT_YEARS) {
            reasons.add("工作年資須至少 " + LoanPolicy.MIN_EMPLOYMENT_YEARS + " 年");
        }
        if (applicant.defaultCount() > LoanPolicy.MAX_DEFAULT_COUNT) {
            reasons.add("違約次數須不超過 " + LoanPolicy.MAX_DEFAULT_COUNT);
        }
        return reasons;
    }
}
