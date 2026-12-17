package com.charlie.loan.unit;

import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.service.RepaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RepaymentServiceTest {
    private final RepaymentService service = new RepaymentService();

    @ParameterizedTest
    @CsvSource({
            "500000, 0.035, 36, 14651.04, 27437.44",
            "300000, 0.085, 24, 13636.70, 27280.86",
            "120000, 0.12, 12, 10661.85, 7942.26",
            "100000, 0.055, 12, 8583.68, 3004.14",
            "120000, 0, 12, 10000.00, 0.00"
    })
    void monthlyPaymentAndTotalInterest(String principal, String rate, int term,
                                        String expectedMonthly, String expectedInterest) {
        BigDecimal p = new BigDecimal(principal);
        BigDecimal r = new BigDecimal(rate);
        assertEquals(new BigDecimal(expectedMonthly), service.monthlyPayment(p, r, term));
        assertEquals(new BigDecimal(expectedInterest), service.totalInterest(p, r, term));
    }

    @Test
    void invalidInputsRejected() {
        assertThrows(InvalidApplicationException.class,
                () -> service.monthlyPayment(BigDecimal.ZERO, BigDecimal.ZERO, 12));
        assertThrows(InvalidApplicationException.class,
                () -> service.monthlyPayment(BigDecimal.TEN, new BigDecimal("-0.01"), 12));
        assertThrows(InvalidApplicationException.class,
                () -> service.monthlyPayment(BigDecimal.TEN, BigDecimal.ZERO, 0));
        assertThrows(InvalidApplicationException.class,
                () -> service.monthlyPayment(null, BigDecimal.ZERO, 12));
        assertThrows(InvalidApplicationException.class,
                () -> service.monthlyPayment(BigDecimal.TEN, null, 12));
    }

    @Test
    void centRoundingDoesNotProduceNegativeInterest() {
        BigDecimal principal = new BigDecimal("0.14");
        BigDecimal rate = BigDecimal.ZERO;

        assertEquals(new BigDecimal("0.02"), service.monthlyPayment(principal, rate, 6));
        assertEquals(new BigDecimal("0.00"), service.totalInterest(principal, rate, 6));
    }

    @Test
    void zeroRoundedMonthlyPaymentIsRejected() {
        BigDecimal principal = new BigDecimal("0.01");
        BigDecimal rate = new BigDecimal("0.035");
        assertThrows(InvalidApplicationException.class,
                () -> service.monthlyPayment(principal, rate, 360));
        assertThrows(InvalidApplicationException.class,
                () -> service.totalInterest(principal, rate, 360));
    }
}
