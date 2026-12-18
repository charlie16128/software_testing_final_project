package com.charlie.loan.unit;

import com.charlie.loan.service.LoanLimitService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoanLimitServiceTest {
    private final LoanLimitService service = new LoanLimitService();

    @ParameterizedTest
    @CsvSource({
            "50000, 100, 1200000.00",
            "50000, 80, 1200000.00",
            "50000, 79, 900000.00",
            "50000, 65, 900000.00",
            "50000, 64, 600000.00",
            "50000, 50, 600000.00",
            "50000, 49, 300000.00",
            "50000, 35, 300000.00",
            "50000, 34, 0.00",
            "200000, 100, 3000000.00"
    })
    void limitByScoreWithCap(String income, int score, String expected) {
        assertEquals(new BigDecimal(expected), service.maxLimit(new BigDecimal(income), score));
    }

    @Test
    void invalidIncomeGivesZero() {
        assertEquals(new BigDecimal("0.00"), service.maxLimit(BigDecimal.ZERO, 100));
        assertEquals(new BigDecimal("0.00"), service.maxLimit(null, 100));
    }
}
