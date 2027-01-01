package com.fintech.loanportal.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fintech.loanportal.entity.ApplicationStatus;
import com.fintech.loanportal.entity.EmploymentStatus;
import com.fintech.loanportal.entity.LoanApplication;
import com.fintech.loanportal.entity.LoanType;
import com.fintech.loanportal.entity.StatusChange;
import com.fintech.loanportal.service.AffordabilityCheck;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.function.Function;

public record ApplicationDetail(
        Long id,
        String reference,
        LoanType loanType,
        String productName,
        String purpose,
        BigDecimal amount,
        BigDecimal annualRate,
        int termMonths,
        BigDecimal monthlyPayment,
        BigDecimal totalInterest,
        BigDecimal netMonthlyIncome,
        BigDecimal monthlyExpenses,
        BigDecimal existingRepayments,
        EmploymentStatus employmentStatus,
        String employerName,
        ApplicationStatus status,
        String decisionNote,
        Instant submittedAt,
        Instant decidedAt,
        List<HistoryEntry> history,
        @JsonInclude(JsonInclude.Include.NON_NULL) Review review) {

    public record HistoryEntry(ApplicationStatus status, String note, String changedBy, Instant changedAt) {
    }

    /** Only sent to administrators. */
    public record Review(
            UserResponse applicant, BigDecimal repaymentRatio, BigDecimal leftAfterCosts, List<String> concerns) {
    }

    public static ApplicationDetail forBorrower(LoanApplication application) {
        return from(application, null, change ->
                change.getChangedBy().getId().equals(application.getUser().getId()) ? "You" : "LoanMe");
    }

    public static ApplicationDetail forAdmin(LoanApplication application) {
        Review review = new Review(
                UserResponse.from(application.getUser()),
                application.getRepaymentRatio(),
                application.getLeftAfterCosts(),
                AffordabilityCheck.concerns(application));
        return from(application, review, change -> change.getChangedBy().getFullName());
    }

    private static ApplicationDetail from(
            LoanApplication application, Review review, Function<StatusChange, String> changedBy) {
        return new ApplicationDetail(
                application.getId(),
                application.getReference(),
                application.getProduct().getLoanType(),
                application.getProduct().getName(),
                application.getPurpose(),
                application.getAmount(),
                application.getAnnualRate(),
                application.getTermMonths(),
                application.getMonthlyPayment(),
                application.getTotalInterest(),
                application.getNetMonthlyIncome(),
                application.getMonthlyExpenses(),
                application.getExistingRepayments(),
                application.getEmploymentStatus(),
                application.getEmployerName(),
                application.getStatus(),
                application.getDecisionNote(),
                application.getSubmittedAt(),
                application.getDecidedAt(),
                application.getHistory().stream()
                        .map(change -> new HistoryEntry(
                                change.getStatus(), change.getNote(), changedBy.apply(change), change.getChangedAt()))
                        .toList(),
                review);
    }
}
