package com.charlie.loan.model;
public enum RepaymentMethod {
    EQUAL_PAYMENT("本息平均"), EQUAL_PRINCIPAL("本金平均");
    private final String label;
    RepaymentMethod(String label) { this.label=label; }
    @Override public String toString() { return label; }
}
