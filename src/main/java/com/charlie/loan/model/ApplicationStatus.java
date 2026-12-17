package com.charlie.loan.model;

import java.util.Set;

/** 申請狀態與合法轉換（狀態機）。 */
public enum ApplicationStatus {
    SUBMITTED,
    APPROVED,
    REJECTED,
    MANUAL_REVIEW,
    CANCELLED;

    private static final java.util.Map<ApplicationStatus, Set<ApplicationStatus>> TRANSITIONS =
            java.util.Map.of(
                    SUBMITTED, Set.of(APPROVED, REJECTED, MANUAL_REVIEW, CANCELLED),
                    MANUAL_REVIEW, Set.of(APPROVED, REJECTED, CANCELLED),
                    APPROVED, Set.of(),
                    REJECTED, Set.of(),
                    CANCELLED, Set.of());

    public boolean canTransitionTo(ApplicationStatus next) {
        return next != null && TRANSITIONS.get(this).contains(next);
    }

    public boolean isTerminal() {
        return TRANSITIONS.get(this).isEmpty();
    }
}
