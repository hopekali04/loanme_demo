package com.fintech.loanportal.entity;

import com.fintech.loanportal.exception.NotFoundException;
import com.fintech.loanportal.service.LoanCalculator.Quote;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Balances are worked out from the schedule and the payments, so they cannot drift from the records. */
@Entity
@Table(name = "loans")
public class Loan {

    @Id
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id")
    private LoanApplication application;

    private LocalDate paidOutOn;

    private Instant createdAt = Instant.now();

    @ElementCollection
    @CollectionTable(name = "loan_instalments", joinColumns = @JoinColumn(name = "loan_id"))
    @OrderBy("number")
    private List<Instalment> instalments = new ArrayList<>();

    @OneToMany(mappedBy = "loan", cascade = CascadeType.PERSIST)
    @OrderBy("paidOn DESC, id DESC")
    private List<Payment> payments = new ArrayList<>();

    protected Loan() {
    }

    public Loan(LoanApplication application, LocalDate paidOutOn, Quote quote) {
        this.application = application;
        this.paidOutOn = paidOutOn;
        quote.schedule().forEach(part -> instalments.add(new Instalment(
                part.number(), paidOutOn.plusMonths(part.number()), part.principal(), part.interest())));
    }

    public Payment addPayment(
            BigDecimal amount, LocalDate paidOn, PaymentMethod method, String reference, User admin) {
        Payment payment = new Payment(this, amount, paidOn, method, reference, admin);
        payments.add(payment);
        return payment;
    }

    public Payment cancelPayment(Long paymentId, String reason, User admin) {
        Payment payment = payments.stream()
                .filter(candidate -> candidate.getId().equals(paymentId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("That payment does not exist."));
        payment.cancel(reason, admin);
        return payment;
    }

    public BigDecimal getTotal() {
        return instalments.stream().map(Instalment::payment).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getPaid() {
        return payments.stream()
                .filter(payment -> !payment.isCancelled())
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getOutstanding() {
        return getTotal().subtract(getPaid());
    }

    public enum InstalmentStatus {
        PAID,
        OVERDUE,
        DUE
    }

    public record InstalmentProgress(Instalment instalment, BigDecimal paid, InstalmentStatus status) {

        public BigDecimal left() {
            return instalment.payment().subtract(paid);
        }
    }

    /** Money received pays the oldest instalment first. An instalment is overdue from the day after it is due. */
    public List<InstalmentProgress> progress(LocalDate today) {
        List<InstalmentProgress> progress = new ArrayList<>();
        BigDecimal remaining = getPaid();
        for (Instalment instalment : instalments) {
            BigDecimal paid = remaining.min(instalment.payment());
            remaining = remaining.subtract(paid);
            InstalmentStatus status = paid.compareTo(instalment.payment()) == 0 ? InstalmentStatus.PAID
                    : instalment.dueOn().isBefore(today) ? InstalmentStatus.OVERDUE
                    : InstalmentStatus.DUE;
            progress.add(new InstalmentProgress(instalment, paid, status));
        }
        return progress;
    }

    public Long getId() {
        return id;
    }

    public LoanApplication getApplication() {
        return application;
    }

    public LocalDate getPaidOutOn() {
        return paidOutOn;
    }

    public List<Payment> getPayments() {
        return payments;
    }
}
