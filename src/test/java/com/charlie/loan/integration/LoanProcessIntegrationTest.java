package com.charlie.loan.integration;

import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.model.Applicant;
import com.charlie.loan.model.ApplicationStatus;
import com.charlie.loan.model.LoanApplication;
import com.charlie.loan.model.LoanDecision;
import com.charlie.loan.model.RiskLevel;
import com.charlie.loan.service.LoanApprovalService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 端到端流程：驗證 → DTI → 評分 → 資格 → 額度/利率/還款 → 狀態。 */
class LoanProcessIntegrationTest {
    private final LoanApprovalService service = new LoanApprovalService();

    @Test
    void fullApprovalFlowIsConsistent() {
        LoanApplication application = new LoanApplication(
                new Applicant("王小明", 35, new BigDecimal("80000"), new BigDecimal("10000"), 6, 0),
                new BigDecimal("500000"), 36);
        LoanDecision d = service.process(application);
        assertEquals(ApplicationStatus.APPROVED, d.status());
        assertEquals(RiskLevel.LOW, d.riskLevel());
        assertEquals(new BigDecimal("0.1250"), d.debtToIncomeRatio());
        assertEquals(new BigDecimal("0.035"), d.annualInterestRate());
        assertEquals(new BigDecimal("14651.04"), d.monthlyPayment());
        assertEquals(new BigDecimal("27437.44"), d.totalInterest());
    }

    @Test
    void invalidInputStopsFlowBeforeStatusChange() {
        LoanApplication application = new LoanApplication(
                new Applicant("未成年", 17, new BigDecimal("50000"), BigDecimal.ZERO, 1, 0),
                new BigDecimal("100000"), 12);
        assertThrows(InvalidApplicationException.class, () -> service.process(application));
        assertEquals(ApplicationStatus.SUBMITTED, application.status());
    }

    @Test
    void manualReviewThenApproveFlow() {
        LoanApplication application = new LoanApplication(
                new Applicant("李小華", 23, new BigDecimal("30000"), new BigDecimal("12000"), 1, 1),
                new BigDecimal("300000"), 24);
        LoanDecision d = service.process(application);
        assertEquals(ApplicationStatus.MANUAL_REVIEW, d.status());
        assertTrue(d.approvedAmount().signum() > 0);
        application.transitionTo(ApplicationStatus.APPROVED);
        assertEquals(ApplicationStatus.APPROVED, application.status());
    }
}
