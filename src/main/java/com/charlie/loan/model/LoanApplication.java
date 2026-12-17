package com.charlie.loan.model;

import java.math.BigDecimal;
import java.util.Objects;

/** 貸款申請，含狀態管理。 */
public final class LoanApplication {
    private final Applicant applicant;
    private final BigDecimal requestedAmount;
    private final int termMonths;
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    public LoanApplication(Applicant applicant, BigDecimal requestedAmount, int termMonths) {
        this.applicant = applicant;
        this.requestedAmount = requestedAmount;
        this.termMonths = termMonths;
    }

    public Applicant applicant() {
        return applicant;
    }

    public BigDecimal requestedAmount() {
        return requestedAmount;
    }

    public int termMonths() {
        return termMonths;
    }

    public ApplicationStatus status() {
        return status;
    }

    public void transitionTo(ApplicationStatus next) {
        Objects.requireNonNull(next, "next status");
        if (!status.canTransitionTo(next)) {
            throw new IllegalStateException("非法狀態轉換: " + status + " -> " + next);
        }
        status = next;
    }

    public void cancel() {
        transitionTo(ApplicationStatus.CANCELLED);
    }
}
