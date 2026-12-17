package com.charlie.loan.unit;

import com.charlie.loan.model.Applicant;
import com.charlie.loan.service.CreditScoringService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreditScoringServiceTest {
    private final CreditScoringService service = new CreditScoringService();

    private Applicant applicant(int age, String income, String debt, int years, int defaults) {
        return new Applicant("測試", age, new BigDecimal(income), new BigDecimal(debt), years, defaults);
    }

    @Test
    void excellentApplicantScores96() {
        assertEquals(96, service.score(applicant(35, "80000", "10000", 6, 0)));
    }

    @Test
    void manualReviewApplicantScores50() {
        assertEquals(50, service.score(applicant(23, "30000", "12000", 1, 1)));
    }

    @Test
    void perfectAndWorstScores() {
        assertEquals(100, service.score(applicant(40, "120000", "0", 10, 0)));
        int worst = service.score(applicant(70, "10000", "9000", 0, 3));
        assertEquals(4, worst);
        assertTrue(worst >= 0 && worst <= 100);
    }

    /** Pairwise 組合案例（pairwise-cases.csv）。 */
    @ParameterizedTest
    @CsvFileSource(resources = "/pairwise-cases.csv", numLinesToSkip = 1)
    void pairwiseCases(int age, String income, String debt, int years, int defaults, int expected) {
        assertEquals(expected, service.score(applicant(age, income, debt, years, defaults)));
    }
}
