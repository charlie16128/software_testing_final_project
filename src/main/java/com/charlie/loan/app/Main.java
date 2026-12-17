package com.charlie.loan.app;

import com.charlie.loan.model.Applicant;
import com.charlie.loan.model.LoanApplication;
import com.charlie.loan.model.LoanDecision;
import com.charlie.loan.service.LoanApprovalService;

import java.math.BigDecimal;

/** 命令列示範：核准 / 人工審核 / 拒絕三種情境（教學模擬資料）。 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        LoanApprovalService service = new LoanApprovalService();
        print(service, new LoanApplication(
                new Applicant("王小明", 35, new BigDecimal("80000"), new BigDecimal("10000"), 6, 0),
                new BigDecimal("500000"), 36));
        print(service, new LoanApplication(
                new Applicant("李小華", 23, new BigDecimal("30000"), new BigDecimal("12000"), 1, 1),
                new BigDecimal("300000"), 24));
        print(service, new LoanApplication(
                new Applicant("張小強", 22, new BigDecimal("22000"), new BigDecimal("15000"), 1, 2),
                new BigDecimal("200000"), 12));
    }

    private static void print(LoanApprovalService service, LoanApplication application) {
        LoanDecision d = service.process(application);
        System.out.printf("%s | 狀態=%s 評分=%d 風險=%s DTI=%s 核准金額=%s 年利率=%s 月付=%s 總利息=%s 原因=%s%n",
                application.applicant().name(), d.status(), d.creditScore(), d.riskLevel(),
                d.debtToIncomeRatio(), d.approvedAmount(), d.annualInterestRate(),
                d.monthlyPayment(), d.totalInterest(), d.reasons());
    }
}
