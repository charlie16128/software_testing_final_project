package com.charlie.loan.service;

import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.model.RepaymentMethod;
import java.math.*;
import java.util.ArrayList;
import java.util.List;

/** Cent-accurate schedule: final instalment settles rounding remainder. */
public final class PaymentScheduleService {
    public record Instalment(int month, BigDecimal principal, BigDecimal interest, BigDecimal payment, BigDecimal balance) {}
    public record Summary(List<Instalment> rows, BigDecimal totalInterest, BigDecimal totalPaid) {
        public Summary { rows = List.copyOf(rows); }
    }
    private static BigDecimal money(BigDecimal x) { return x.setScale(2, RoundingMode.HALF_UP); }
    public Summary schedule(BigDecimal principal, BigDecimal annualRate, int months, RepaymentMethod method) {
        if (principal == null || principal.signum() <= 0 || principal.stripTrailingZeros().scale() > 2)
            throw new InvalidApplicationException("本金需為正且最多兩位小數");
        if (annualRate == null || annualRate.signum() < 0 || annualRate.compareTo(BigDecimal.ONE) > 0)
            throw new InvalidApplicationException("利率須介於0與1");
        if (months < 1 || months > 360 || method == null)
            throw new InvalidApplicationException("還款方式或期數不合法");
        BigDecimal balance = money(principal);
        BigDecimal rate = annualRate.divide(BigDecimal.valueOf(12), MathContext.DECIMAL128);
        BigDecimal equalPrincipal = principal.divide(BigDecimal.valueOf(months), 2, RoundingMode.DOWN);
        BigDecimal fixed = method == RepaymentMethod.EQUAL_PAYMENT
                ? new RepaymentService().monthlyPayment(principal, annualRate, months) : BigDecimal.ZERO;
        List<Instalment> rows = new ArrayList<>();
        BigDecimal interestTotal = money(BigDecimal.ZERO), total = interestTotal;
        for (int month = 1; month <= months; month++) {
            BigDecimal interest = money(balance.multiply(rate));
            BigDecimal part = method == RepaymentMethod.EQUAL_PRINCIPAL ? equalPrincipal : fixed.subtract(interest);
            part = month == months ? balance : part.max(BigDecimal.ZERO).min(balance);
            balance = balance.subtract(part);
            BigDecimal payment = part.add(interest);
            rows.add(new Instalment(month, part, interest, payment, balance));
            interestTotal = interestTotal.add(interest);
            total = total.add(payment);
        }
        return new Summary(rows, interestTotal, total);
    }
}
