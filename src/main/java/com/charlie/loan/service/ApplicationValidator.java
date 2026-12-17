package com.charlie.loan.service;

import com.charlie.loan.exception.InvalidApplicationException;
import com.charlie.loan.model.Applicant;
import com.charlie.loan.model.LoanApplication;
import com.charlie.loan.rule.LoanPolicy;

import java.math.BigDecimal;

/** 輸入合法性驗證（EP：合法/非法分區）。 */
public final class ApplicationValidator {

    public void validate(LoanApplication application) {
        if (application == null) {
            throw new InvalidApplicationException("申請不可為空");
        }
        validateApplicant(application.applicant());
        BigDecimal amount = application.requestedAmount();
        if (amount == null || amount.compareTo(LoanPolicy.MIN_REQUESTED_AMOUNT) < 0) {
            throw new InvalidApplicationException(
                    "申請金額不可低於 " + LoanPolicy.MIN_REQUESTED_AMOUNT);
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidApplicationException("申請金額最多兩位小數");
        }
        if (amount.compareTo(LoanPolicy.MAX_REQUESTED_AMOUNT) > 0) {
            throw new InvalidApplicationException("申請金額不可超過 " + LoanPolicy.MAX_REQUESTED_AMOUNT);
        }
        int term = application.termMonths();
        if (term < LoanPolicy.MIN_TERM_MONTHS || term > LoanPolicy.MAX_TERM_MONTHS) {
            throw new InvalidApplicationException(
                    "期數必須介於 " + LoanPolicy.MIN_TERM_MONTHS + " 與 " + LoanPolicy.MAX_TERM_MONTHS + " 個月");
        }
    }

    public void validateApplicant(Applicant applicant) {
        if (applicant == null) {
            throw new InvalidApplicationException("申請人不可為空");
        }
        if (applicant.name() == null || applicant.name().isBlank()) {
            throw new InvalidApplicationException("申請人姓名不可空白");
        }
        if (applicant.age() < LoanPolicy.MIN_AGE || applicant.age() > LoanPolicy.MAX_AGE) {
            throw new InvalidApplicationException(
                    "年齡必須介於 " + LoanPolicy.MIN_AGE + " 與 " + LoanPolicy.MAX_AGE);
        }
        if (applicant.monthlyIncome() == null || applicant.monthlyIncome().signum() <= 0) {
            throw new InvalidApplicationException("月收入必須大於 0");
        }
        if (applicant.monthlyDebt() == null || applicant.monthlyDebt().signum() < 0) {
            throw new InvalidApplicationException("每月既有負債不可為負");
        }
        if (applicant.employmentYears() < 0) {
            throw new InvalidApplicationException("工作年資不可為負");
        }
        if (applicant.defaultCount() < 0) {
            throw new InvalidApplicationException("違約次數不可為負");
        }
    }
}
