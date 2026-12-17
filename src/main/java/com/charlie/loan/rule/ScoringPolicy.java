package com.charlie.loan.rule;

import java.math.BigDecimal;

/** 信用評分規則集中管理（教學模擬）。 */
public final class ScoringPolicy {
    public static final BigDecimal DTI_EXCELLENT = new BigDecimal("0.20");
    public static final BigDecimal DTI_GOOD = new BigDecimal("0.35");
    public static final BigDecimal DTI_FAIR = new BigDecimal("0.50");
    public static final BigDecimal DTI_POOR = new BigDecimal("0.65");

    private ScoringPolicy() {
    }

    public static int dtiPoints(BigDecimal dti) {
        if (dti.compareTo(DTI_EXCELLENT) <= 0) {
            return 30;
        }
        if (dti.compareTo(DTI_GOOD) <= 0) {
            return 24;
        }
        if (dti.compareTo(DTI_FAIR) <= 0) {
            return 16;
        }
        if (dti.compareTo(DTI_POOR) <= 0) {
            return 8;
        }
        return 0;
    }

    public static int incomePoints(BigDecimal monthlyIncome) {
        if (monthlyIncome.compareTo(new BigDecimal("100000")) >= 0) {
            return 20;
        }
        if (monthlyIncome.compareTo(new BigDecimal("60000")) >= 0) {
            return 16;
        }
        if (monthlyIncome.compareTo(new BigDecimal("40000")) >= 0) {
            return 12;
        }
        if (monthlyIncome.compareTo(new BigDecimal("25000")) >= 0) {
            return 8;
        }
        if (monthlyIncome.compareTo(new BigDecimal("15000")) >= 0) {
            return 4;
        }
        return 0;
    }

    public static int employmentPoints(int employmentYears) {
        if (employmentYears >= 5) {
            return 20;
        }
        if (employmentYears >= 3) {
            return 16;
        }
        if (employmentYears >= 1) {
            return 12;
        }
        return 4;
    }

    public static int defaultPoints(int defaultCount) {
        if (defaultCount == 0) {
            return 20;
        }
        if (defaultCount == 1) {
            return 8;
        }
        return 0;
    }

    public static int agePoints(int age) {
        if (age >= 25 && age <= 55) {
            return 10;
        }
        if ((age >= 20 && age <= 24) || (age >= 56 && age <= 65)) {
            return 6;
        }
        return 0;
    }
}
