package com.charlie.loan.model;

/** 依信用評分劃分的風險等級。 */
public enum RiskLevel {
    LOW, MEDIUM, HIGH, VERY_HIGH;

    public static void validateScore(int score) {
        if (score < 0 || score > 100) {
            throw new com.charlie.loan.exception.InvalidApplicationException("評分必須介於 0 與 100");
        }
    }

    public static RiskLevel fromScore(int score) {
        validateScore(score);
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
