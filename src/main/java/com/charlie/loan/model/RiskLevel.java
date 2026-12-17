package com.charlie.loan.model;

/** 依信用評分劃分的風險等級。 */
public enum RiskLevel {
    LOW, MEDIUM, HIGH, VERY_HIGH;

    public static RiskLevel fromScore(int score) {
        if (score >= 80) {
            return LOW;
        }
        if (score >= 65) {
            return MEDIUM;
        }
        if (score >= 50) {
            return HIGH;
        }
        return VERY_HIGH;
    }
}
