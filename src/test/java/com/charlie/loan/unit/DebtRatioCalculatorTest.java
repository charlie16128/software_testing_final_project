package com.charlie.loan.unit;

import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.service.DebtRatioCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DebtRatioCalculatorTest {
    private final DebtRatioCalculator calculator = new DebtRatioCalculator();

    @ParameterizedTest
    @CsvSource({
            "0, 50000, 0.0000",
            "10000, 80000, 0.1250",
            "12000, 30000, 0.4000",
            "1, 3, 0.3333",
            "2, 3, 0.6667",
            "60000, 50000, 1.2000"
    })
    void calculatesDtiWithHalfUp(String debt, String income, String expected) {
        assertEquals(new BigDecimal(expected),
                calculator.calculate(new BigDecimal(debt), new BigDecimal(income)));
    }

    @Test
    void invalidInputsRejected() {
        assertThrows(InvalidApplicationException.class,
                () -> calculator.calculate(BigDecimal.TEN, BigDecimal.ZERO));
        assertThrows(InvalidApplicationException.class,
                () -> calculator.calculate(BigDecimal.TEN, new BigDecimal("-1")));
        assertThrows(InvalidApplicationException.class,
                () -> calculator.calculate(new BigDecimal("-1"), BigDecimal.TEN));
        assertThrows(InvalidApplicationException.class,
                () -> calculator.calculate(null, BigDecimal.TEN));
        assertThrows(InvalidApplicationException.class,
                () -> calculator.calculate(BigDecimal.TEN, null));
    }
}
