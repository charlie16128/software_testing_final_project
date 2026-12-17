package com.charlie.loan.whitebox;

import com.charlie.loan.model.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

class StateMatrixTest {
    static Stream<Arguments> statePairs() {
        return Arrays.stream(ApplicationStatus.values()).flatMap(from ->
                Arrays.stream(ApplicationStatus.values()).map(to -> Arguments.of(from,to)));
    }
    @ParameterizedTest
    @MethodSource("statePairs")
    void all25Pairs(ApplicationStatus from, ApplicationStatus to) {
        Set<ApplicationStatus> allowed = switch(from) {
            case SUBMITTED -> EnumSet.of(ApplicationStatus.APPROVED,ApplicationStatus.REJECTED,
                    ApplicationStatus.MANUAL_REVIEW,ApplicationStatus.CANCELLED);
            case MANUAL_REVIEW -> EnumSet.of(ApplicationStatus.APPROVED,ApplicationStatus.REJECTED,ApplicationStatus.CANCELLED);
            default -> EnumSet.noneOf(ApplicationStatus.class);
        };
        var app=new LoanApplication(new Applicant("A",35,BigDecimal.TEN,BigDecimal.ZERO,1,0),BigDecimal.TEN,1);
        if(from!=ApplicationStatus.SUBMITTED) app.transitionTo(from);
        assertEquals(allowed.contains(to),from.canTransitionTo(to));
        assertEquals(allowed.isEmpty(),from.isTerminal());
        if(allowed.contains(to)) { app.transitionTo(to); assertEquals(to,app.status()); }
        else { assertThrows(IllegalStateException.class,()->app.transitionTo(to)); assertEquals(from,app.status()); }
    }
}
