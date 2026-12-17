package com.charlie.loan.service;

import com.charlie.loan.exception.InvalidApplicationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 負債收入比 DTI = 每月既有負債 / 月收入，scale 4、HALF_UP。 */
public final class DebtRatioCalculator {
    public static final int SCALE = 4;

    public BigDecimal calculate(BigDecimal monthlyDebt, BigDecimal monthlyIncome) {
        if (monthlyIncome == null || monthlyIncome.signum() <= 0) {
            throw new InvalidApplicationException("月收入必須大於 0 才能計算 DTI");
        }
        if (monthlyDebt == null || monthlyDebt.signum() < 0) {
            throw new InvalidApplicationException("每月既有負債不可為負");
        }
        return monthlyDebt.divide(monthlyIncome, SCALE, RoundingMode.HALF_UP);
    }
}
