package com.charlie.loan.model;

import java.math.BigDecimal;

/** 模擬申請人資料。金額單位為新台幣。 */
public record Applicant(
        String name,
        int age,
        BigDecimal monthlyIncome,
        BigDecimal monthlyDebt,
        int employmentYears,
        int defaultCount) {
}
