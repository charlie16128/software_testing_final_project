package com.charlie.loan.unit;

import com.charlie.loan.model.Applicant;
import com.charlie.loan.service.LoanEligibilityService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanEligibilityServiceTest {
    private final LoanEligibilityService service = new LoanEligibilityService();

    private Applicant applicant(int age, String income, int years, int defaults) {
        return new Applicant("測試", age, new BigDecimal(income), BigDecimal.ZERO, years, defaults);
    }

    @Test
    void allConditionsMetIsEligible() {
        Applicant a = applicant(35, "50000", 3, 0);
        assertTrue(service.isEligible(a, new BigDecimal("0.30")));
        assertEquals(List.of(), service.failureReasons(a, new BigDecimal("0.30")));
    }

    @Test
    void boundaryValuesAreEligible() {
        assertTrue(service.isEligible(applicant(20, "20000", 1, 1), new BigDecimal("0.50")));
        assertTrue(service.isEligible(applicant(65, "20000", 1, 1), new BigDecimal("0.50")));
    }

    @Test
    void eachFailureReported() {
        Applicant a = applicant(19, "19999", 0, 2);
        assertFalse(service.isEligible(a, new BigDecimal("0.51")));
        assertEquals(5, service.failureReasons(a, new BigDecimal("0.51")).size());
        assertFalse(service.isEligible(applicant(66, "50000", 3, 0), new BigDecimal("0.30")));
        assertEquals(1, service.failureReasons(applicant(66, "50000", 3, 0),
                new BigDecimal("0.30")).size());
    }
}
