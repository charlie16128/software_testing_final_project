package com.charlie.loan.whitebox;

import com.charlie.loan.model.Applicant;
import com.charlie.loan.service.LoanEligibilityService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MC/DC：資格條件 = 年齡 ∧ 收入 ∧ DTI ∧ 年資 ∧ 違約。
 * 基準案例全真；每次只翻轉一個條件，結果由真變假，證明各條件獨立影響。
 */
class LoanDecisionMCDCTest {
    private final LoanEligibilityService service = new LoanEligibilityService();
    private static final BigDecimal OK_DTI = new BigDecimal("0.30");

    private Applicant applicant(int age, String income, int years, int defaults) {
        return new Applicant("MC/DC", age, new BigDecimal(income), BigDecimal.ZERO, years, defaults);
    }

    @Test
    void baselineAllTrue() {
        assertTrue(service.isEligible(applicant(35, "50000", 3, 0), OK_DTI));
    }

    @Test
    void ageIndependentlyAffectsOutcome() {
        assertFalse(service.isEligible(applicant(19, "50000", 3, 0), OK_DTI));
        assertFalse(service.isEligible(applicant(66, "50000", 3, 0), OK_DTI));
    }

    @Test
    void incomeIndependentlyAffectsOutcome() {
        assertFalse(service.isEligible(applicant(35, "19999", 3, 0), OK_DTI));
    }

    @Test
    void dtiIndependentlyAffectsOutcome() {
        assertFalse(service.isEligible(applicant(35, "50000", 3, 0), new BigDecimal("0.51")));
    }

    @Test
    void employmentIndependentlyAffectsOutcome() {
        assertFalse(service.isEligible(applicant(35, "50000", 0, 0), OK_DTI));
    }

    @Test
    void defaultsIndependentlyAffectOutcome() {
        assertFalse(service.isEligible(applicant(35, "50000", 3, 2), OK_DTI));
    }
}
