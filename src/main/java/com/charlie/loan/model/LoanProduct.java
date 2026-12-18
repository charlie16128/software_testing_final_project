package com.charlie.loan.model;

import java.math.BigDecimal;

/** Loan product rules defined by this application. */
public enum LoanProduct {
    PERSONAL("信貸", 1, 84, "3000000", "0", 50, "0.000"),
    AUTO("車貸", 12, 84, "2000000", "0.80", 55, "-0.005"),
    HOME("房貸", 12, 360, "3000000", "0.75", 65, "-0.010");

    private final String label;
    private final int minMonths, maxMonths, minScore;
    private final BigDecimal cap, loanToValue, adjustment;
    LoanProduct(String label, int minMonths, int maxMonths, String cap, String ltv, int minScore, String adjustment) {
        this.label=label; this.minMonths=minMonths; this.maxMonths=maxMonths; this.minScore=minScore;
        this.cap=new BigDecimal(cap); this.loanToValue=new BigDecimal(ltv); this.adjustment=new BigDecimal(adjustment);
    }
    public int minMonths() { return minMonths; }
    public int maxMonths() { return maxMonths; }
    public int minScore() { return minScore; }
    public BigDecimal cap() { return cap; }
    public BigDecimal loanToValue() { return loanToValue; }
    public BigDecimal adjustment() { return adjustment; }
    @Override public String toString() { return label; }
}
