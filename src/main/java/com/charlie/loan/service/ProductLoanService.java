package com.charlie.loan.service;

import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.model.*;
import java.math.*;
import java.util.ArrayList;
import java.util.List;

/** Product-level underwriting using the shared eligibility and scoring rules. */
public final class ProductLoanService {
    private final ApplicationValidator validator = new ApplicationValidator();
    private final DebtRatioCalculator ratios = new DebtRatioCalculator();
    private final CreditScoringService scores = new CreditScoringService();
    private final LoanEligibilityService eligibility = new LoanEligibilityService();
    private final LoanLimitService limits = new LoanLimitService();
    private final InterestRateService rates = new InterestRateService();
    private final RepaymentService repayments = new RepaymentService();

    public LoanDecision process(LoanApplication application, LoanProduct product, BigDecimal collateral) {
        validator.validate(application);
        if (application.status() != ApplicationStatus.SUBMITTED) throw new IllegalStateException("案件已處理");
        validateProduct(product, collateral, application.termMonths());
        Applicant applicant = application.applicant();
        BigDecimal dti = ratios.calculate(applicant.monthlyDebt(), applicant.monthlyIncome());
        int score = scores.score(applicant, dti);
        RiskLevel risk = RiskLevel.fromScore(score);
        BigDecimal rate = rates.annualRate(risk).add(product.adjustment());
        List<String> reasons = new ArrayList<>(eligibility.failureReasons(applicant, dti));
        if (score < product.minScore()) reasons.add("未達產品最低評分");
        if (!reasons.isEmpty()) return decision(application, ApplicationStatus.REJECTED, score, risk, dti,
                BigDecimal.ZERO, rate, reasons);
        BigDecimal limit = limits.maxLimit(applicant.monthlyIncome(), score).min(product.cap());
        if (product != LoanProduct.PERSONAL) limit = limit.min(collateral.multiply(product.loanToValue()));
        BigDecimal amount = application.requestedAmount().min(limit).setScale(2, RoundingMode.DOWN);
        if (amount.signum() == 0 || repayments.isTooSmall(amount, rate, application.termMonths())) {
            return decision(application, ApplicationStatus.REJECTED, score, risk, dti,
                    BigDecimal.ZERO, rate, List.of("金額不足以攤還"));
        }
        if (amount.compareTo(application.requestedAmount()) < 0) reasons.add("受額度或擔保品限制");
        ApplicationStatus status = score >= 65 ? ApplicationStatus.APPROVED : ApplicationStatus.MANUAL_REVIEW;
        reasons.add(status == ApplicationStatus.APPROVED ? "符合核准門檻" : "需要人工複核");
        return decision(application, status, score, risk, dti, amount, rate, reasons);
    }

    private void validateProduct(LoanProduct product, BigDecimal collateral, int term) {
        if (product == null) throw new InvalidApplicationException("請選擇貸款產品");
        if (term < product.minMonths() || term > product.maxMonths()) throw new InvalidApplicationException("產品期數超出範圍");
        if (product != LoanProduct.PERSONAL && (collateral == null || collateral.signum() <= 0))
            throw new InvalidApplicationException("擔保品價值必須大於零");
    }

    private LoanDecision decision(LoanApplication app, ApplicationStatus status, int score, RiskLevel risk,
                                  BigDecimal dti, BigDecimal amount, BigDecimal rate, List<String> reasons) {
        BigDecimal monthly = BigDecimal.ZERO.setScale(2), interest = monthly;
        if (amount.signum() > 0) {
            monthly = repayments.monthlyPayment(amount, rate, app.termMonths());
            interest = repayments.totalInterest(amount, rate, app.termMonths());
        }
        app.transitionTo(status);
        return new LoanDecision(status, score, risk, dti, amount.setScale(2), rate, monthly, interest, reasons);
    }
}
