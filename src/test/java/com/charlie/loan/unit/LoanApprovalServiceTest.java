package com.charlie.loan.unit;

import com.charlie.loan.model.Applicant;
import com.charlie.loan.model.ApplicationStatus;
import com.charlie.loan.model.LoanApplication;
import com.charlie.loan.model.LoanDecision;
import com.charlie.loan.service.LoanApprovalService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanApprovalServiceTest {
    private final LoanApprovalService service = new LoanApprovalService();

    private LoanApplication app(int age, String income, String debt, int years, int defaults,
                                String amount, int term) {
        return new LoanApplication(
                new Applicant("測試", age, new BigDecimal(income), new BigDecimal(debt), years, defaults),
                new BigDecimal(amount), term);
    }

    @Test
    void excellentApplicantApprovedInFull() {
        LoanApplication application = app(35, "80000", "10000", 6, 0, "500000", 36);
        LoanDecision d = service.process(application);
        assertEquals(ApplicationStatus.APPROVED, d.status());
        assertEquals(ApplicationStatus.APPROVED, application.status());
        assertEquals(96, d.creditScore());
        assertEquals(new BigDecimal("500000.00"), d.approvedAmount());
        assertEquals(new BigDecimal("14651.04"), d.monthlyPayment());
    }

    @Test
    void approvedAmountCappedByLimit() {
        // 分數 74（MEDIUM，倍數 18）：收入 35000 → 上限 630000，申請 900000 只核 630000
        LoanDecision d = service.process(app(28, "35000", "12000", 2, 0, "900000", 24));
        assertEquals(ApplicationStatus.APPROVED, d.status());
        assertEquals(new BigDecimal("630000.00"), d.approvedAmount());
        assertTrue(d.reasons().stream().anyMatch(r -> r.contains("最大額度")));
    }

    @Test
    void midScoreGoesToManualReview() {
        LoanDecision d = service.process(app(23, "30000", "12000", 1, 1, "300000", 24));
        assertEquals(ApplicationStatus.MANUAL_REVIEW, d.status());
        assertEquals(50, d.creditScore());
        assertEquals(new BigDecimal("300000.00"), d.approvedAmount());
        assertEquals(new BigDecimal("13636.70"), d.monthlyPayment());
    }

    @Test
    void ineligibleRejectedWithReasons() {
        LoanDecision d = service.process(app(22, "22000", "15000", 1, 2, "200000", 12));
        assertEquals(ApplicationStatus.REJECTED, d.status());
        assertEquals(new BigDecimal("0.00"), d.approvedAmount());
        assertEquals(new BigDecimal("0.00"), d.monthlyPayment());
        assertTrue(d.reasons().size() >= 2);
    }

    @Test
    void eligibleButLowScoreRejected() {
        // 具資格但評分 < 50：收入 20000、DTI 0.5、年資 1、違約 1、年齡 20
        // 分數 = 16 + 4 + 12 + 8 + 6 = 46
        LoanDecision d = service.process(app(20, "20000", "10000", 1, 1, "100000", 12));
        assertEquals(ApplicationStatus.REJECTED, d.status());
        assertEquals(46, d.creditScore());
    }

    /** Decision Table：decision-table.csv。 */
    @ParameterizedTest
    @CsvFileSource(resources = "/decision-table.csv", numLinesToSkip = 1)
    void decisionTable(int age, String income, String debt, int years, int defaults,
                       String amount, int term, ApplicationStatus expected) {
        assertEquals(expected, service.process(app(age, income, debt, years, defaults, amount, term)).status());
    }

    @Test
    void reprocessingAndIllegalTransitionsRejected() {
        LoanApplication application = app(35, "80000", "10000", 6, 0, "500000", 36);
        service.process(application);
        assertThrows(IllegalStateException.class, () -> service.process(application));
        assertThrows(IllegalStateException.class, application::cancel);
        assertThrows(IllegalStateException.class,
                () -> application.transitionTo(ApplicationStatus.SUBMITTED));
    }

    @Test
    void stateTransitions() {
        LoanApplication application = app(35, "80000", "10000", 6, 0, "500000", 36);
        application.cancel();
        assertEquals(ApplicationStatus.CANCELLED, application.status());
        assertTrue(application.status().isTerminal());

        LoanApplication manual = app(23, "30000", "12000", 1, 1, "300000", 24);
        service.process(manual);
        manual.transitionTo(ApplicationStatus.APPROVED);
        assertEquals(ApplicationStatus.APPROVED, manual.status());
    }
}
