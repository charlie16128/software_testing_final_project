package com.charlie.loan.unit;

import com.charlie.loan.model.*;
import com.charlie.loan.service.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

class ProductPairwiseTest {
    // L9 orthogonal array: product, income, term, collateral. Each pair of factors covers 3×3 levels.
    private static final int[][] CASES = {
        {0,0,0,0},{0,1,1,1},{0,2,2,2},
        {1,0,1,2},{1,1,2,0},{1,2,0,1},
        {2,0,2,1},{2,1,0,2},{2,2,1,0}
    };
    static Stream<Arguments> cases() {
        return Arrays.stream(CASES).map(x->Arguments.of(x[0],x[1],x[2],x[3]));
    }
    @Test void verifiesEveryPair() {
        for(int i=0;i<4;i++) for(int j=i+1;j<4;j++) {
            Set<String> pairs=new HashSet<>();
            for(int[] row:CASES) pairs.add(row[i]+":"+row[j]);
            assertEquals(9,pairs.size(),"factors "+i+" and "+j);
        }
    }
    @ParameterizedTest @MethodSource("cases")
    void approvedAmountMatchesIndependentOracle(int product,int income,int term,int collateral) {
        BigDecimal salary=BigDecimal.valueOf(new int[]{60000,80000,100000}[income]);
        int months=new int[]{12,36,84}[term];
        BigDecimal asset=BigDecimal.valueOf(new int[]{100000,400000,1000000}[collateral]);
        BigDecimal requested=new BigDecimal("500000");
        var app=new LoanApplication(new Applicant("Pairwise",35,salary,BigDecimal.ZERO,6,0),requested,months);
        var d=new ProductLoanService().process(app,LoanProduct.values()[product],asset);
        BigDecimal expected=switch(product) {
            case 0 -> requested;
            case 1 -> requested.min(asset.multiply(new BigDecimal("0.80")));
            default -> requested.min(asset.multiply(new BigDecimal("0.75")));
        };
        assertEquals(ApplicationStatus.APPROVED,d.status());
        assertEquals(expected.setScale(2),d.approvedAmount());
        assertEquals(new BigDecimal(new String[]{"0.035","0.030","0.025"}[product]),d.annualInterestRate());
    }
}
