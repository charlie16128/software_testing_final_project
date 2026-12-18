package com.charlie.loan.rule;

import java.math.BigDecimal;

/** 貸款資格、額度與利率規則集中管理（教學模擬）。 */
public final class LoanPolicy {
    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 75;
    public static final int ELIGIBLE_MIN_AGE = 20;
    public static final int ELIGIBLE_MAX_AGE = 65;
    public static final BigDecimal ELIGIBLE_MIN_INCOME = new BigDecimal("20000");
    public static final BigDecimal MAX_DTI = new BigDecimal("0.50");
    public static final int MIN_EMPLOYMENT_YEARS = 1;
    public static final int MAX_DEFAULT_COUNT = 1;
    public static final BigDecimal MIN_REQUESTED_AMOUNT = new BigDecimal("0.01");
    public static final BigDecimal MAX_REQUESTED_AMOUNT = new BigDecimal("10000000");
    public static final BigDecimal ABSOLUTE_LIMIT = new BigDecimal("3000000");
    public static final int MIN_TERM_MONTHS = 1;
    public static final int MAX_TERM_MONTHS = 360;
    public static final int APPROVAL_SCORE = 65;
    public static final int MANUAL_REVIEW_SCORE = 50;

    private LoanPolicy() {
    }

    public static int limitMultiplier(int score) {
        if (score >= 80) {
            return 24;
        }
        if (score >= 65) {
            return 18;
        }
        if (score >= 50) {
            return 12;
        }
        if (score >= 35) {
            return 6;
        }
        return 0;
    }
}
