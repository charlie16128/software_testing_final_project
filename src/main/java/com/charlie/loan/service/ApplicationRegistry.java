package com.charlie.loan.service;

import com.charlie.loan.model.*;
import com.charlie.loan.exception.InvalidApplicationException;
import java.math.*;
import java.util.*;

/** In-memory case registry; decisions remain synchronized with status changes. */
public final class ApplicationRegistry {
    public record Entry(int id, LoanApplication application, LoanProduct product, LoanDecision decision) {}
    public record Statistics(int total, int approved, int rejected, int pending, int cancelled, BigDecimal approvedAmount) {}
    private final Map<Integer, Entry> entries = new LinkedHashMap<>();
    private final ProductLoanService service = new ProductLoanService();
    private int nextId = 1;

    public Entry submit(LoanApplication application, LoanProduct product, BigDecimal collateral) {
        LoanDecision decision = service.process(application, product, collateral);
        Entry entry = new Entry(nextId++, application, product, decision);
        entries.put(entry.id(), entry);
        return entry;
    }

    public Entry get(int id) {
        Entry entry = entries.get(id);
        if (entry == null) throw new InvalidApplicationException("查無申請編號");
        return entry;
    }

    public Entry review(int id, boolean approve, String reason) {
        Entry entry = get(id);
        if (entry.application().status() != ApplicationStatus.MANUAL_REVIEW)
            throw new IllegalStateException("僅人工審核案件可複核");
        if (reason == null || reason.isBlank()) throw new InvalidApplicationException("請填寫審核原因");
        return replace(entry, approve ? ApplicationStatus.APPROVED : ApplicationStatus.REJECTED, reason);
    }

    public Entry cancel(int id) {
        return replace(get(id), ApplicationStatus.CANCELLED, "使用者取消");
    }

    private Entry replace(Entry entry, ApplicationStatus status, String reason) {
        LoanDecision previous = entry.decision();
        List<String> reasons = new ArrayList<>(previous.reasons());
        reasons.add(reason);
        boolean keep = status == ApplicationStatus.APPROVED;
        BigDecimal zero = BigDecimal.ZERO.setScale(2);
        LoanDecision next = new LoanDecision(status, previous.creditScore(), previous.riskLevel(),
                previous.debtToIncomeRatio(), keep ? previous.approvedAmount() : zero,
                previous.annualInterestRate(), keep ? previous.monthlyPayment() : zero,
                keep ? previous.totalInterest() : zero, reasons);
        entry.application().transitionTo(status);
        Entry replacement = new Entry(entry.id(), entry.application(), entry.product(), next);
        entries.put(entry.id(), replacement);
        return replacement;
    }

    public List<Entry> search(String keyword, ApplicationStatus status) {
        String query = keyword == null ? "" : keyword.strip().toLowerCase(Locale.ROOT);
        return entries.values().stream()
                .filter(e -> status == null || e.decision().status() == status)
                .filter(e -> e.application().applicant().name().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public Statistics statistics() {
        int approved=0, rejected=0, pending=0, cancelled=0;
        BigDecimal amount = BigDecimal.ZERO.setScale(2);
        for (Entry entry : entries.values()) {
            switch (entry.decision().status()) {
                case APPROVED -> { approved++; amount=amount.add(entry.decision().approvedAmount()); }
                case REJECTED -> rejected++;
                case MANUAL_REVIEW, SUBMITTED -> pending++;
                case CANCELLED -> cancelled++;
            }
        }
        return new Statistics(entries.size(),approved,rejected,pending,cancelled,amount);
    }
}
