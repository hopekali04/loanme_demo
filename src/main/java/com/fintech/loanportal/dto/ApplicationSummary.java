package com.fintech.loanportal.dto;

import com.fintech.loanportal.entity.ApplicationStatus;
import com.fintech.loanportal.entity.LoanApplication;
import java.math.BigDecimal;
import java.time.Instant;

public record ApplicationSummary(
        Long id,
        String reference,
        String productName,
        String applicantName,
        BigDecimal amount,
        int termMonths,
        BigDecimal monthlyPayment,
        ApplicationStatus status,
        Instant submittedAt) {

    public static ApplicationSummary from(LoanApplication application) {
        return new ApplicationSummary(
                application.getId(),
                application.getReference(),
                application.getProduct().getName(),
                application.getUser().getFullName(),
                application.getAmount(),
                application.getTermMonths(),
                application.getMonthlyPayment(),
                application.getStatus(),
                application.getSubmittedAt());
    }
}
