package com.charlie.loan.unit;

import com.charlie.loan.model.RiskLevel;
import com.charlie.loan.service.InterestRateService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InterestRateServiceTest {
    private final InterestRateService service = new InterestRateService();

    @ParameterizedTest
    @CsvSource({
            "100, LOW, 0.035",
            "80, LOW, 0.035",
            "79, MEDIUM, 0.055",
            "65, MEDIUM, 0.055",
            "64, HIGH, 0.085",
            "50, HIGH, 0.085",
            "49, VERY_HIGH, 0.12",
            "0, VERY_HIGH, 0.12"
    })
    void rateByScoreAndRisk(int score, RiskLevel risk, String expected) {
        assertEquals(risk, RiskLevel.fromScore(score));
        assertEquals(new BigDecimal(expected), service.annualRate(risk));
        assertEquals(new BigDecimal(expected), service.annualRateForScore(score));
    }

    @Test
    void allRiskLevelsCovered() {
        assertEquals(4, RiskLevel.values().length);
    }
}
