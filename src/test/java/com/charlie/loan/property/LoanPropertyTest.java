package com.charlie.loan.property;

import com.charlie.loan.model.Applicant;
import com.charlie.loan.service.CreditScoringService;
import com.charlie.loan.service.DebtRatioCalculator;
import com.charlie.loan.service.LoanLimitService;
import com.charlie.loan.service.RepaymentService;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** jqwik 屬性測試：不變條件。 */
class LoanPropertyTest {
    private final CreditScoringService scoring = new CreditScoringService();
    private final DebtRatioCalculator dtiCalculator = new DebtRatioCalculator();
    private final LoanLimitService limitService = new LoanLimitService();
    private final RepaymentService repayment = new RepaymentService();

    @Property
    void scoreAlwaysWithin0To100(@ForAll @IntRange(min = 18, max = 75) int age,
                                 @ForAll @LongRange(min = 1, max = 500_000) long income,
                                 @ForAll @LongRange(min = 0, max = 500_000) long debt,
                                 @ForAll @IntRange(min = 0, max = 40) int years,
                                 @ForAll @IntRange(min = 0, max = 10) int defaults) {
        int score = scoring.score(new Applicant("屬性", age,
                BigDecimal.valueOf(income), BigDecimal.valueOf(debt), years, defaults));
        assertTrue(score >= 0 && score <= 100);
    }

    @Property
    void higherDebtNeverRaisesScore(@ForAll @LongRange(min = 20_000, max = 200_000) long income,
                                    @ForAll @LongRange(min = 0, max = 100_000) long debt,
                                    @ForAll @LongRange(min = 0, max = 100_000) long extraDebt) {
        Applicant base = new Applicant("屬性", 35, BigDecimal.valueOf(income),
                BigDecimal.valueOf(debt), 5, 0);
        Applicant worse = new Applicant("屬性", 35, BigDecimal.valueOf(income),
                BigDecimal.valueOf(debt + extraDebt), 5, 0);
        assertTrue(scoring.score(worse) <= scoring.score(base));
    }

    @Property
    void dtiIsNonNegativeAndMonotonic(@ForAll @LongRange(min = 1, max = 200_000) long income,
                                      @ForAll @LongRange(min = 0, max = 200_000) long debt) {
        BigDecimal dti = dtiCalculator.calculate(BigDecimal.valueOf(debt), BigDecimal.valueOf(income));
        assertTrue(dti.signum() >= 0);
        BigDecimal higher = dtiCalculator.calculate(
                BigDecimal.valueOf(debt + income), BigDecimal.valueOf(income));
        assertTrue(higher.compareTo(dti) >= 0);
    }

    @Property
    void limitNeverExceedsAbsoluteCap(@ForAll @LongRange(min = 1, max = 10_000_000) long income,
                                      @ForAll @IntRange(min = 0, max = 100) int score) {
        BigDecimal limit = limitService.maxLimit(BigDecimal.valueOf(income), score);
        assertTrue(limit.signum() >= 0);
        assertTrue(limit.compareTo(new BigDecimal("3000000")) <= 0);
    }

    @Property
    void totalRepaymentAtLeastPrincipal(@ForAll @LongRange(min = 1_000, max = 3_000_000) long principal,
                                        @ForAll @IntRange(min = 0, max = 2000) int rateBasisPoints,
                                        @ForAll @IntRange(min = 1, max = 360) int term) {
        BigDecimal p = BigDecimal.valueOf(principal);
        BigDecimal rate = BigDecimal.valueOf(rateBasisPoints).movePointLeft(4);
        BigDecimal monthly = repayment.monthlyPayment(p, rate, term);
        BigDecimal total = monthly.multiply(BigDecimal.valueOf(term));
        BigDecimal roundingTolerance = BigDecimal.valueOf(term).multiply(new BigDecimal("0.005"));
        assertTrue(total.add(roundingTolerance).compareTo(p) >= 0);
        assertTrue(repayment.totalInterest(p, rate, term).signum() >= 0);
    }
}
