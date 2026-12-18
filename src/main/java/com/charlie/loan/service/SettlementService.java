package com.charlie.loan.service;

import com.charlie.loan.exception.InvalidApplicationException;
import java.math.*;

/** Educational early repayment and late-fee rules. */
public final class SettlementService {
    public record EarlyPayment(BigDecimal paidPrincipal, BigDecimal fee, BigDecimal remaining, BigDecimal total) {}
    public record LatePayment(int overdueDays, BigDecimal fee, BigDecimal total, String status) {}
    private static BigDecimal money(BigDecimal value) { return value.setScale(2,RoundingMode.HALF_UP); }
    private static void positive(BigDecimal value) {
        if (value == null || value.signum() <= 0 || value.stripTrailingZeros().scale() > 2)
            throw new InvalidApplicationException("金額需為正且最多兩位小數");
    }
    public EarlyPayment earlyPayment(BigDecimal remaining, BigDecimal payment, int monthsElapsed) {
        positive(remaining); positive(payment);
        if (payment.compareTo(remaining) > 0 || monthsElapsed < 0 || monthsElapsed > 360)
            throw new InvalidApplicationException("提前還款超過本金或期數不合法");
        BigDecimal rate = monthsElapsed < 12 ? new BigDecimal("0.02")
                : monthsElapsed < 24 ? new BigDecimal("0.01") : BigDecimal.ZERO;
        BigDecimal fee = money(payment.multiply(rate));
        return new EarlyPayment(money(payment), fee, money(remaining.subtract(payment)), money(payment.add(fee)));
    }
    public LatePayment latePayment(BigDecimal due, int overdueDays) {
        positive(due);
        if (overdueDays < 0 || overdueDays > 3650) throw new InvalidApplicationException("逾期天數不合法");
        BigDecimal fee = overdueDays <= 3 ? BigDecimal.ZERO : due.multiply(new BigDecimal("0.0005"))
                .multiply(BigDecimal.valueOf(overdueDays - 3)).min(due.multiply(new BigDecimal("0.10")));
        String status = overdueDays == 0 ? "準時" : overdueDays <= 3 ? "寬限"
                : overdueDays <= 30 ? "逾期" : "嚴重逾期";
        return new LatePayment(overdueDays, money(fee), money(due.add(fee)), status);
    }
}
