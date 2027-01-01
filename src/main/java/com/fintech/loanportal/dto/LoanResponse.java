package com.fintech.loanportal.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fintech.loanportal.entity.Loan;
import com.fintech.loanportal.entity.Loan.InstalmentProgress;
import com.fintech.loanportal.entity.Loan.InstalmentStatus;
import com.fintech.loanportal.entity.Payment;
import com.fintech.loanportal.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record LoanResponse(
        LocalDate paidOutOn,
        BigDecimal total,
        BigDecimal paid,
        BigDecimal outstanding,
        BigDecimal overdue,
        NextPayment next,
        List<InstalmentRow> instalments,
        List<PaymentRow> payments) {

    /** The oldest instalment that is not fully paid, or null when the loan is repaid. */
    public record NextPayment(LocalDate dueOn, BigDecimal amount) {
    }

    public record InstalmentRow(
            int number, LocalDate dueOn, BigDecimal payment, BigDecimal principal, BigDecimal interest,
            BigDecimal paid, InstalmentStatus status) {
    }

    public record PaymentRow(
            Long id, BigDecimal amount, LocalDate paidOn, PaymentMethod method, String reference,
            boolean cancelled, String cancelReason,
            @JsonInclude(JsonInclude.Include.NON_NULL) String recordedBy) {
    }

    public static LoanResponse forBorrower(Loan loan, LocalDate today) {
        return from(loan, today, false);
    }

    public static LoanResponse forAdmin(Loan loan, LocalDate today) {
        return from(loan, today, true);
    }

    private static LoanResponse from(Loan loan, LocalDate today, boolean showStaff) {
        List<InstalmentProgress> progress = loan.progress(today);
        return new LoanResponse(
                loan.getPaidOutOn(),
                loan.getTotal(),
                loan.getPaid(),
                loan.getOutstanding(),
                progress.stream()
                        .filter(row -> row.status() == InstalmentStatus.OVERDUE)
                        .map(InstalmentProgress::left)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                progress.stream()
                        .filter(row -> row.status() != InstalmentStatus.PAID)
                        .findFirst()
                        .map(row -> new NextPayment(row.instalment().dueOn(), row.left()))
                        .orElse(null),
                progress.stream().map(LoanResponse::row).toList(),
                loan.getPayments().stream().map(payment -> row(payment, showStaff)).toList());
    }

    private static InstalmentRow row(InstalmentProgress progress) {
        var instalment = progress.instalment();
        return new InstalmentRow(
                instalment.number(), instalment.dueOn(), instalment.payment(), instalment.principal(),
                instalment.interest(), progress.paid(), progress.status());
    }

    private static PaymentRow row(Payment payment, boolean showStaff) {
        return new PaymentRow(
                payment.getId(), payment.getAmount(), payment.getPaidOn(), payment.getMethod(), payment.getReference(),
                payment.isCancelled(), payment.getCancelReason(),
                showStaff ? payment.getRecordedBy().getFullName() : null);
    }
}
