package com.charlie.loan.service;

import com.charlie.loan.exception.InvalidApplicationException;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * 每月本息攤還：PMT = P·r(1+r)^n / ((1+r)^n − 1)，r = 年利率/12。
 * 中間計算 MathContext(20)，月付與總利息以未捨入 PMT 計算後各自取 scale 2、HALF_UP。
 */
public final class RepaymentService {
    private static final MathContext MC = new MathContext(20);

    public BigDecimal monthlyPayment(BigDecimal principal, BigDecimal annualRate, int termMonths) {
        validate(principal, annualRate, termMonths);
        BigDecimal payment = unroundedMonthlyPayment(principal, annualRate, termMonths)
                .setScale(2, RoundingMode.HALF_UP);
        if (payment.signum() <= 0) {
            throw new InvalidApplicationException("月付金額四捨五入後不可為 0");
        }
        return payment;
    }

    /** Whether the rounded instalment would be zero (validated inputs). */
    public boolean isTooSmall(BigDecimal principal, BigDecimal annualRate, int termMonths) {
        validate(principal, annualRate, termMonths);
        return unroundedMonthlyPayment(principal, annualRate, termMonths)
                .setScale(2, RoundingMode.HALF_UP).signum() <= 0;
    }

    public BigDecimal totalInterest(BigDecimal principal, BigDecimal annualRate, int termMonths) {
        monthlyPayment(principal, annualRate, termMonths);
        return unroundedMonthlyPayment(principal, annualRate, termMonths)
                .multiply(BigDecimal.valueOf(termMonths), MC)
                .subtract(principal)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal unroundedMonthlyPayment(BigDecimal principal, BigDecimal annualRate, int termMonths) {
        if (annualRate.signum() == 0) {
            return principal.divide(BigDecimal.valueOf(termMonths), MC);
        }
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(12), MC);
        BigDecimal factor = BigDecimal.ONE.add(monthlyRate).pow(termMonths, MC);
        return principal.multiply(monthlyRate, MC)
                .multiply(factor, MC)
                .divide(factor.subtract(BigDecimal.ONE), MC);
    }

    private void validate(BigDecimal principal, BigDecimal annualRate, int termMonths) {
        if (principal == null || principal.signum() <= 0) {
            throw new InvalidApplicationException("本金必須大於 0");
        }
        if (annualRate == null || annualRate.signum() < 0) {
            throw new InvalidApplicationException("年利率不可為負");
        }
        if (termMonths <= 0 || termMonths > 360) {
            throw new InvalidApplicationException("期數必須大於 0");
        }
    }

}
