package com.fintech.loanportal.entity;

import com.fintech.loanportal.exception.ConflictException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "loan_payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", updatable = false)
    private Loan loan;

    private BigDecimal amount;

    private LocalDate paidOn;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by", updatable = false)
    private User recordedBy;

    private Instant recordedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelled_by")
    private User cancelledBy;

    private Instant cancelledAt;

    private String cancelReason;

    protected Payment() {
    }

    Payment(Loan loan, BigDecimal amount, LocalDate paidOn, PaymentMethod method, String reference, User recordedBy) {
        this.loan = loan;
        this.amount = amount;
        this.paidOn = paidOn;
        this.method = method;
        this.reference = reference;
        this.recordedBy = recordedBy;
    }

    void cancel(String reason, User admin) {
        if (isCancelled()) {
            throw new ConflictException("This payment is already cancelled.");
        }
        this.cancelReason = reason;
        this.cancelledBy = admin;
        this.cancelledAt = Instant.now();
    }

    public boolean isCancelled() {
        return cancelledAt != null;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getPaidOn() {
        return paidOn;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public String getReference() {
        return reference;
    }

    public User getRecordedBy() {
        return recordedBy;
    }

    public String getCancelReason() {
        return cancelReason;
    }
}
