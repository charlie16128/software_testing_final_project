package com.charlie.loan.regression;

import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.model.*;
import com.charlie.loan.service.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Regression cases also run on the imported cty revision to prove the original failures. */
class OriginalDefectsTest {
    private static BigDecimal b(String s) { return new BigDecimal(s); }
    private final Applicant good = new Applicant("測試",35,b("80000"),b("10000"),6,0);

    @Test void B01_tinyLoanReturnsRejectionNotException() {
        LoanApplication app = new LoanApplication(good,b("0.01"),360);
        assertEquals(ApplicationStatus.REJECTED,new LoanApprovalService().process(app).status());
        assertEquals(ApplicationStatus.REJECTED,app.status());
    }
    @Test void B02_fractionalCentMustNotRoundAboveRequested() {
        assertThrows(InvalidApplicationException.class,
                () -> new LoanApprovalService().process(new LoanApplication(good,b("100.005"),1)));
    }
    @Test void B03_nullScoreApplicantDomainException() {
        assertThrows(InvalidApplicationException.class, () -> new CreditScoringService().score(null));
    }
    @Test void B04_negativeDtiCannotEarnExcellentScore() {
        assertThrows(InvalidApplicationException.class, () -> new CreditScoringService().score(good,b("-0.1")));
    }
    @Test void B05_negativeDtiCannotQualify() {
        assertThrows(InvalidApplicationException.class, () -> new LoanEligibilityService().isEligible(good,b("-0.1")));
    }
    @Test void B06_nullApplicantInFailureReasons() {
        assertThrows(InvalidApplicationException.class, () -> new LoanEligibilityService().failureReasons(null,b("0.2")));
    }
    @Test void B07_scoreAbove100CannotMapToLowRisk() {
        assertThrows(InvalidApplicationException.class, () -> RiskLevel.fromScore(101));
    }
    @Test void B08_negativeScoreCannotComputeLimit() {
        assertThrows(InvalidApplicationException.class, () -> new LoanLimitService().maxLimit(b("50000"),-1));
    }
    @Test void B09_nullRiskDomainException() {
        assertThrows(InvalidApplicationException.class, () -> new InterestRateService().annualRate(null));
    }
    @Test void B10_nullTransitionIsNotLegal() {
        assertFalse(ApplicationStatus.SUBMITTED.canTransitionTo(null));
    }
    @Test void B11_repaymentTermBeyond360() {
        assertThrows(InvalidApplicationException.class, () -> new RepaymentService().monthlyPayment(b("100000"),b("0.035"),361));
    }
    @Test void nullNameAndDti() {
        assertThrows(InvalidApplicationException.class, () -> new ApplicationValidator().validateApplicant(
                new Applicant(null,35,b("80000"),b("10000"),6,0)));
        assertThrows(InvalidApplicationException.class, () -> new CreditScoringService().score(good,null));
        assertThrows(InvalidApplicationException.class, () -> new LoanEligibilityService().isEligible(good,null));
    }
}
