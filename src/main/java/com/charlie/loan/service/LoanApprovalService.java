package com.charlie.loan.service;

import com.charlie.loan.model.ApplicationStatus;
import com.charlie.loan.model.LoanApplication;
import com.charlie.loan.model.LoanDecision;
import com.charlie.loan.model.RiskLevel;
import com.charlie.loan.rule.LoanPolicy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** 整合審核流程：驗證 → DTI → 評分 → 資格 → 決策（Decision Table）。 */
public final class LoanApprovalService {
    private final ApplicationValidator validator = new ApplicationValidator();
    private final DebtRatioCalculator debtRatioCalculator = new DebtRatioCalculator();
    private final CreditScoringService scoringService = new CreditScoringService();
    private final LoanEligibilityService eligibilityService = new LoanEligibilityService();
    private final LoanLimitService limitService = new LoanLimitService();
    private final InterestRateService interestRateService = new InterestRateService();
    private final RepaymentService repaymentService = new RepaymentService();

    public LoanDecision process(LoanApplication application) {
        validator.validate(application);
        if (application.status() != ApplicationStatus.SUBMITTED) {
            throw new IllegalStateException("僅 SUBMITTED 狀態可審核，目前狀態: " + application.status());
        }
        BigDecimal dti = debtRatioCalculator.calculate(
                application.applicant().monthlyDebt(), application.applicant().monthlyIncome());
        int score = scoringService.score(application.applicant(), dti);
        RiskLevel risk = RiskLevel.fromScore(score);
        BigDecimal rate = interestRateService.annualRate(risk);
        List<String> reasons = new ArrayList<>();

        if (!eligibilityService.isEligible(application.applicant(), dti)) {
            reasons.addAll(eligibilityService.failureReasons(application.applicant(), dti));
            return decide(application, ApplicationStatus.REJECTED, score, risk, dti,
                    BigDecimal.ZERO, rate, reasons);
        }
        BigDecimal limit = limitService.maxLimit(application.applicant().monthlyIncome(), score);
        BigDecimal approved = application.requestedAmount().min(limit)
                .setScale(2, RoundingMode.HALF_UP);
        if (score >= LoanPolicy.MANUAL_REVIEW_SCORE
                && repaymentService.isTooSmall(approved, rate, application.termMonths())) {
            reasons.add("金額不足以按所選期數攤還");
            return decide(application, ApplicationStatus.REJECTED, score, risk, dti, BigDecimal.ZERO, rate, reasons);
        }
        if (score >= LoanPolicy.APPROVAL_SCORE) {
            reasons.add("評分達核准門檻 " + LoanPolicy.APPROVAL_SCORE);
            if (approved.compareTo(application.requestedAmount()) < 0) {
                reasons.add("核准金額受最大額度限制: " + limit);
            }
            return decide(application, ApplicationStatus.APPROVED, score, risk, dti, approved, rate, reasons);
        }
        if (score >= LoanPolicy.MANUAL_REVIEW_SCORE) {
            reasons.add("評分介於人工審核區間，需人工複核");
            return decide(application, ApplicationStatus.MANUAL_REVIEW, score, risk, dti, approved, rate, reasons);
        }
        reasons.add("信用評分不足 " + LoanPolicy.MANUAL_REVIEW_SCORE);
        return decide(application, ApplicationStatus.REJECTED, score, risk, dti,
                BigDecimal.ZERO, rate, reasons);
    }

    private LoanDecision decide(LoanApplication application, ApplicationStatus status, int score,
                                RiskLevel risk, BigDecimal dti, BigDecimal approved,
                                BigDecimal rate, List<String> reasons) {
        BigDecimal monthly = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalInterest = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (approved.signum() > 0) {
            monthly = repaymentService.monthlyPayment(approved, rate, application.termMonths());
            totalInterest = repaymentService.totalInterest(approved, rate, application.termMonths());
        }
        application.transitionTo(status);
        return new LoanDecision(status, score, risk, dti,
                approved.setScale(2, RoundingMode.HALF_UP), rate, monthly, totalInterest, reasons);
    }
}
