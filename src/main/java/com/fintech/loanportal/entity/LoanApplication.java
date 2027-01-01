package com.fintech.loanportal.entity;

import com.fintech.loanportal.exception.ConflictException;
import com.fintech.loanportal.service.LoanCalculator.Quote;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "loan_applications")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_type", updatable = false)
    private LoanProduct product;

    private String purpose;

    @Column(precision = 14, scale = 2)
    private BigDecimal amount;

    /** Copied from the product so later rate changes do not alter submitted applications. */
    @Column(precision = 6, scale = 4)
    private BigDecimal annualRate;

    private int termMonths;

    @Column(precision = 14, scale = 2)
    private BigDecimal monthlyPayment;

    @Column(precision = 14, scale = 2)
    private BigDecimal totalInterest;

    @Column(precision = 14, scale = 2)
    private BigDecimal netMonthlyIncome;

    @Column(precision = 14, scale = 2)
    private BigDecimal monthlyExpenses;

    @Column(precision = 14, scale = 2)
    private BigDecimal existingRepayments;

    @Enumerated(EnumType.STRING)
    private EmploymentStatus employmentStatus;

    private String employerName;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    private String decisionNote;

    private Instant submittedAt;

    private Instant decidedAt;

    private Instant updatedAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "application", cascade = CascadeType.PERSIST)
    @OrderBy("changedAt, id")
    private List<StatusChange> history = new ArrayList<>();

    protected LoanApplication() {
    }

    public LoanApplication(User user, LoanProduct product, String purpose, BigDecimal amount, int termMonths, Quote quote) {
        this.user = user;
        this.product = product;
        this.purpose = purpose;
        this.amount = amount;
        this.termMonths = termMonths;
        this.annualRate = product.getAnnualRate();
        this.monthlyPayment = quote.monthlyPayment();
        this.totalInterest = quote.totalInterest();
        this.submittedAt = Instant.now();
        setStatus(ApplicationStatus.SUBMITTED, null, user);
    }

    public void setFinances(
            BigDecimal netMonthlyIncome,
            BigDecimal monthlyExpenses,
            BigDecimal existingRepayments,
            EmploymentStatus employmentStatus,
            String employerName) {
        this.netMonthlyIncome = netMonthlyIncome;
        this.monthlyExpenses = monthlyExpenses;
        this.existingRepayments = existingRepayments;
        this.employmentStatus = employmentStatus;
        this.employerName = employerName;
    }

    public void changeStatus(ApplicationStatus next, String note, User actor) {
        if (!status.canBecome(next)) {
            throw new ConflictException(next == ApplicationStatus.PAID_OUT && status.isOpen()
                    ? "Approve this application before paying it out."
                    : "This application is already " + status.label() + ".");
        }
        if (next == ApplicationStatus.APPROVED || next == ApplicationStatus.REJECTED) {
            this.decisionNote = note;
            this.decidedAt = Instant.now();
        }
        setStatus(next, note, actor);
    }

    private void setStatus(ApplicationStatus next, String note, User actor) {
        this.status = next;
        this.updatedAt = Instant.now();
        this.history.add(new StatusChange(this, next, note, actor, updatedAt));
    }

    /** Share of net income that goes to loan repayments, including this loan. */
    public BigDecimal getRepaymentRatio() {
        return monthlyPayment.add(existingRepayments).divide(netMonthlyIncome, 4, RoundingMode.HALF_UP);
    }

    public BigDecimal getLeftAfterCosts() {
        return netMonthlyIncome.subtract(monthlyExpenses).subtract(existingRepayments).subtract(monthlyPayment);
    }

    public String getReference() {
        return "LN-%06d".formatted(id);
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public LoanProduct getProduct() {
        return product;
    }

    public String getPurpose() {
        return purpose;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getAnnualRate() {
        return annualRate;
    }

    public int getTermMonths() {
        return termMonths;
    }

    public BigDecimal getMonthlyPayment() {
        return monthlyPayment;
    }

    public BigDecimal getTotalInterest() {
        return totalInterest;
    }

    public BigDecimal getNetMonthlyIncome() {
        return netMonthlyIncome;
    }

    public BigDecimal getMonthlyExpenses() {
        return monthlyExpenses;
    }

    public BigDecimal getExistingRepayments() {
        return existingRepayments;
    }

    public EmploymentStatus getEmploymentStatus() {
        return employmentStatus;
    }

    public String getEmployerName() {
        return employerName;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public String getDecisionNote() {
        return decisionNote;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }

    public List<StatusChange> getHistory() {
        return history;
    }
}
