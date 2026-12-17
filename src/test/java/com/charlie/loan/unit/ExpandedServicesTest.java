package com.charlie.loan.unit;

import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.model.*;
import com.charlie.loan.service.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ExpandedServicesTest {
    static BigDecimal b(String s) { return new BigDecimal(s); }
    static LoanApplication app(String name,int age,String income,String debt,int years,int defaults,String amount,int term) {
        return new LoanApplication(new Applicant(name,age,b(income),b(debt),years,defaults),b(amount),term);
    }
    static LoanApplication good(String amount,int term) { return app("Alice",35,"80000","10000",6,0,amount,term); }
    static LoanApplication manual() { return app("Bob",23,"30000","12000",1,1,"300000",24); }
    static LoanApplication bad() { return app("Carol",19,"80000","10000",6,0,"200000",24); }
    final ProductLoanService products=new ProductLoanService();

    @ParameterizedTest
    @CsvSource({"PERSONAL,1,1000000,500000.00,0.035","PERSONAL,84,1000000,500000.00,0.035",
            "AUTO,12,400000,320000.00,0.030","AUTO,84,1000000,500000.00,0.030",
            "HOME,12,400000,300000.00,0.025","HOME,360,1000000,500000.00,0.025"})
    void productRules(LoanProduct product,int term,String collateral,String amount,String rate) {
        var d=products.process(good("500000",term),product,b(collateral));
        assertEquals(ApplicationStatus.APPROVED,d.status()); assertEquals(b(amount),d.approvedAmount());
        assertEquals(b(rate),d.annualInterestRate());
        assertFalse(product.toString().isBlank());
    }
    @ParameterizedTest
    @CsvSource({"PERSONAL,85","AUTO,11","AUTO,85","HOME,11","HOME,361"})
    void invalidProductTerm(LoanProduct product,int term) {
        assertThrows(InvalidApplicationException.class,()->products.process(good("500000",term),product,b("1000000")));
    }
    @Test void productRejectsInvalidInputsAndLowScore() {
        assertThrows(InvalidApplicationException.class,()->products.process(good("500000",36),null,null));
        assertThrows(InvalidApplicationException.class,()->products.process(good("500000",36),LoanProduct.AUTO,null));
        assertThrows(InvalidApplicationException.class,()->products.process(good("500000",36),LoanProduct.HOME,b("0")));
        assertEquals(ApplicationStatus.REJECTED,products.process(bad(),LoanProduct.PERSONAL,null).status());
        assertEquals(ApplicationStatus.REJECTED,products.process(manual(),LoanProduct.HOME,b("1000000")).status());
        assertEquals(ApplicationStatus.MANUAL_REVIEW,products.process(manual(),LoanProduct.PERSONAL,null).status());
        var app=good("500000",36); products.process(app,LoanProduct.PERSONAL,null);
        assertThrows(IllegalStateException.class,()->products.process(app,LoanProduct.PERSONAL,null));
        assertEquals(ApplicationStatus.REJECTED,products.process(good("0.01",84),LoanProduct.PERSONAL,null).status());
        assertEquals(ApplicationStatus.REJECTED,products.process(good("100",12),LoanProduct.AUTO,b("0.001")).status());
    }

    final PaymentScheduleService schedules=new PaymentScheduleService();
    @ParameterizedTest
    @CsvSource({"EQUAL_PAYMENT,0,12","EQUAL_PAYMENT,0.035,12","EQUAL_PAYMENT,0.12,360",
            "EQUAL_PRINCIPAL,0,1","EQUAL_PRINCIPAL,0.035,12","EQUAL_PRINCIPAL,0.12,360"})
    void scheduleBalances(RepaymentMethod method,String rate,int months) {
        var s=schedules.schedule(b("100000.01"),b(rate),months,method);
        assertEquals(months,s.rows().size()); assertEquals(b("0.00"),s.rows().getLast().balance());
        BigDecimal principal=s.rows().stream().map(PaymentScheduleService.Instalment::principal).reduce(BigDecimal.ZERO,BigDecimal::add);
        assertEquals(b("100000.01"),principal);
        assertEquals(principal.add(s.totalInterest()),s.totalPaid());
        for(var row:s.rows()) {
            assertEquals(row.principal().add(row.interest()),row.payment());
            assertTrue(row.balance().signum()>=0);
        }
        assertFalse(method.toString().isBlank());
    }
    @Test void knownScheduleAndInvalidInputs() {
        var s=schedules.schedule(b("1200"),BigDecimal.ZERO,12,RepaymentMethod.EQUAL_PRINCIPAL);
        assertEquals(b("100.00"),s.rows().getFirst().payment()); assertEquals(b("1200.00"),s.totalPaid());
        assertThrows(InvalidApplicationException.class,()->schedules.schedule(null,b("0"),12,RepaymentMethod.EQUAL_PAYMENT));
        assertThrows(InvalidApplicationException.class,()->schedules.schedule(b("0"),b("0"),12,RepaymentMethod.EQUAL_PAYMENT));
        assertThrows(InvalidApplicationException.class,()->schedules.schedule(b("1.001"),b("0"),12,RepaymentMethod.EQUAL_PAYMENT));
        assertThrows(InvalidApplicationException.class,()->schedules.schedule(b("100"),null,12,RepaymentMethod.EQUAL_PAYMENT));
        assertThrows(InvalidApplicationException.class,()->schedules.schedule(b("100"),b("-0.1"),12,RepaymentMethod.EQUAL_PAYMENT));
        assertThrows(InvalidApplicationException.class,()->schedules.schedule(b("100"),b("1.01"),12,RepaymentMethod.EQUAL_PAYMENT));
        assertThrows(InvalidApplicationException.class,()->schedules.schedule(b("100"),b("0"),0,RepaymentMethod.EQUAL_PAYMENT));
        assertThrows(InvalidApplicationException.class,()->schedules.schedule(b("100"),b("0"),361,RepaymentMethod.EQUAL_PAYMENT));
        assertThrows(InvalidApplicationException.class,()->schedules.schedule(b("100"),b("0"),12,null));
    }

    final SettlementService settlements=new SettlementService();
    @ParameterizedTest
    @CsvSource({"0,400.00","11,400.00","12,200.00","23,200.00","24,0.00","360,0.00"})
    void earlyBoundary(int months,String fee) {
        var e=settlements.earlyPayment(b("100000"),b("20000"),months);
        assertEquals(b(fee),e.fee()); assertEquals(b("80000.00"),e.remaining());
        assertEquals(b("20000.00").add(b(fee)),e.total());
    }
    @ParameterizedTest
    @CsvSource({"0,0.00,準時","1,0.00,寬限","3,0.00,寬限","4,5.00,逾期","30,135.00,逾期","31,140.00,嚴重逾期","203,1000.00,嚴重逾期","3650,1000.00,嚴重逾期"})
    void lateBoundaries(int days,String fee,String status) {
        var l=settlements.latePayment(b("10000"),days);
        assertEquals(b(fee),l.fee());assertEquals(status,l.status());
        assertEquals(b("10000.00").add(b(fee)),l.total());
    }
    @Test void settlementInvalid() {
        assertEquals(b("0.00"),settlements.earlyPayment(b("100"),b("100"),24).remaining());
        assertThrows(InvalidApplicationException.class,()->settlements.earlyPayment(null,b("1"),1));
        assertThrows(InvalidApplicationException.class,()->settlements.earlyPayment(b("100"),b("0"),1));
        assertThrows(InvalidApplicationException.class,()->settlements.earlyPayment(b("100"),b("1.001"),1));
        assertThrows(InvalidApplicationException.class,()->settlements.earlyPayment(b("100"),b("101"),1));
        assertThrows(InvalidApplicationException.class,()->settlements.earlyPayment(b("100"),b("1"),-1));
        assertThrows(InvalidApplicationException.class,()->settlements.earlyPayment(b("100"),b("1"),361));
        assertThrows(InvalidApplicationException.class,()->settlements.latePayment(b("100"),-1));
        assertThrows(InvalidApplicationException.class,()->settlements.latePayment(b("100"),3651));
    }
    @Test void registryLifecycleAndSearch() {
        var r=new ApplicationRegistry();
        assertEquals(0,r.statistics().total());
        var a=r.submit(good("500000",36),LoanProduct.PERSONAL,null);
        var m=r.submit(manual(),LoanProduct.PERSONAL,null);
        var m2=r.submit(manual(),LoanProduct.PERSONAL,null);
        var m3=r.submit(manual(),LoanProduct.PERSONAL,null);
        r.submit(bad(),LoanProduct.PERSONAL,null);
        assertEquals(3,r.statistics().pending());
        assertEquals(List.of(a),r.search(" ALICE ",ApplicationStatus.APPROVED));
        assertEquals(5,r.search(null,null).size());
        assertEquals(0,r.search("unknown",null).size());
        assertThrows(InvalidApplicationException.class,()->r.get(99));
        assertThrows(IllegalStateException.class,()->r.review(a.id(),true,"x"));
        assertThrows(InvalidApplicationException.class,()->r.review(m.id(),true,null));
        assertThrows(InvalidApplicationException.class,()->r.review(m.id(),true,"  "));
        assertEquals(ApplicationStatus.APPROVED,r.review(m.id(),true,"pass").decision().status());
        assertEquals(b("0.00"),r.review(m2.id(),false,"reject").decision().approvedAmount());
        assertEquals(ApplicationStatus.CANCELLED,r.cancel(m3.id()).decision().status());
        assertThrows(IllegalStateException.class,()->r.cancel(a.id()));
        var s=r.statistics();
        assertEquals(2,s.approved()); assertEquals(2,s.rejected()); assertEquals(1,s.cancelled());
        assertEquals(b("800000.00"),s.approvedAmount()); assertEquals(0,s.pending());
    }
}
