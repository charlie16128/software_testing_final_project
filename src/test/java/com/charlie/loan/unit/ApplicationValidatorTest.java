package com.charlie.loan.unit;

import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.model.Applicant;
import com.charlie.loan.model.LoanApplication;
import com.charlie.loan.service.ApplicationValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApplicationValidatorTest {
    private final ApplicationValidator validator = new ApplicationValidator();

    private LoanApplication app(int age, String income, String debt, int years, int defaults,
                                String amount, int term) {
        return new LoanApplication(
                new Applicant("測試", age, new BigDecimal(income), new BigDecimal(debt), years, defaults),
                new BigDecimal(amount), term);
    }

    @Test
    void validApplicationPasses() {
        assertDoesNotThrow(() -> validator.validate(app(35, "80000", "10000", 6, 0, "500000", 36)));
    }

    /** BVA：boundary-cases.csv 門檻 ±1。 */
    @ParameterizedTest
    @CsvFileSource(resources = "/boundary-cases.csv", numLinesToSkip = 1)
    void boundaryCases(int age, String income, String debt, int years, int defaults,
                       String amount, int term, boolean valid) {
        LoanApplication application = app(age, income, debt, years, defaults, amount, term);
        if (valid) {
            assertDoesNotThrow(() -> validator.validate(application));
        } else {
            assertThrows(InvalidApplicationException.class, () -> validator.validate(application));
        }
    }

    @Test
    void nullAndBlankRejected() {
        assertThrows(InvalidApplicationException.class, () -> validator.validate(null));
        assertThrows(InvalidApplicationException.class, () -> validator.validate(
                new LoanApplication(null, BigDecimal.TEN, 12)));
        assertThrows(InvalidApplicationException.class, () -> validator.validate(
                new LoanApplication(new Applicant(" ", 30, BigDecimal.TEN, BigDecimal.ZERO, 1, 0),
                        BigDecimal.TEN, 12)));
        assertThrows(InvalidApplicationException.class, () -> validator.validate(
                new LoanApplication(new Applicant("甲", 30, null, BigDecimal.ZERO, 1, 0),
                        BigDecimal.TEN, 12)));
        assertThrows(InvalidApplicationException.class, () -> validator.validate(
                new LoanApplication(new Applicant("甲", 30, BigDecimal.TEN, null, 1, 0),
                        BigDecimal.TEN, 12)));
        assertThrows(InvalidApplicationException.class, () -> validator.validate(
                new LoanApplication(new Applicant("甲", 30, BigDecimal.TEN, BigDecimal.ZERO, 1, 0),
                        null, 12)));
    }
}
