package com.fintech.loanportal.service;

import com.fintech.loanportal.dto.LoanResponse;
import com.fintech.loanportal.dto.PaymentRequest;
import com.fintech.loanportal.entity.ApplicationStatus;
import com.fintech.loanportal.entity.Loan;
import com.fintech.loanportal.entity.LoanApplication;
import com.fintech.loanportal.entity.Payment;
import com.fintech.loanportal.entity.User;
import com.fintech.loanportal.exception.ConflictException;
import com.fintech.loanportal.exception.InvalidFieldException;
import com.fintech.loanportal.exception.NotFoundException;
import com.fintech.loanportal.notification.Notifications;
import com.fintech.loanportal.repository.LoanApplicationRepository;
import com.fintech.loanportal.repository.LoanRepository;
import com.fintech.loanportal.repository.LoanRepository.ActiveLoan;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Keeps the record of money that staff have sent and received. It does not move any money. */
@Service
@Transactional
public class RepaymentService {

    private final LoanRepository loans;
    private final LoanApplicationRepository applications;
    private final UserService users;
    private final AuditService audit;
    private final Notifications notifications;
    private final Clock clock;

    public RepaymentService(
            LoanRepository loans,
            LoanApplicationRepository applications,
            UserService users,
            AuditService audit,
            Notifications notifications,
            Clock clock) {
        this.loans = loans;
        this.applications = applications;
        this.users = users;
        this.audit = audit;
        this.notifications = notifications;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public LoanResponse getForUser(Long id, Long userId) {
        return LoanResponse.forBorrower(
                loans.findByIdAndApplicationUserId(id, userId).orElseThrow(RepaymentService::notFound), today());
    }

    @Transactional(readOnly = true)
    public LoanResponse get(Long id) {
        return LoanResponse.forAdmin(loans.findById(id).orElseThrow(RepaymentService::notFound), today());
    }

    @Transactional(readOnly = true)
    public Page<ActiveLoan> listActive(boolean overdueOnly, String query, Pageable page) {
        return loans.findActive(today(), overdueOnly, query == null ? "" : query.strip(), page);
    }

    public void payOut(Long id, LocalDate paidOutOn, Long adminId) {
        LoanApplication application = applications.findById(id).orElseThrow(RepaymentService::notFound);
        if (loans.existsById(id)) {
            throw new ConflictException("This loan is already paid out.");
        }
        LocalDate submittedOn = application.getSubmittedAt().atZone(clock.getZone()).toLocalDate();
        requireBetween("paidOutOn", paidOutOn, submittedOn, "the application was sent");

        application.changeStatus(ApplicationStatus.PAID_OUT, null, users.get(adminId));
        Loan loan = loans.save(new Loan(application, paidOutOn, LoanCalculator.quote(
                application.getAmount(), application.getAnnualRate(), application.getTermMonths())));
        audit.record("LOAN_PAID_OUT", "Paid out " + application.getReference(), adminId, id);
        notifications.paidOut(application, loan, today());
    }

    public void recordPayment(Long id, PaymentRequest request, Long adminId) {
        Loan loan = lock(id);
        requireBetween("paidOn", request.paidOn(), loan.getPaidOutOn(), "the loan was paid out");
        BigDecimal outstanding = loan.getOutstanding();
        if (request.amount().compareTo(outstanding) > 0) {
            throw new InvalidFieldException("amount", outstanding.signum() == 0
                    ? "This loan is already repaid"
                    : "Enter %s or less. That is all that is left to pay".formatted(Kwacha.exact(outstanding)));
        }

        User admin = users.get(adminId);
        Payment payment = loan.addPayment(request.amount(), request.paidOn(), request.method(), request.reference().strip(), admin);
        try {
            loans.flush();
        } catch (DataIntegrityViolationException e) {
            throw new InvalidFieldException("reference", "A payment with this number is already recorded");
        }
        LoanApplication application = loan.getApplication();
        audit.record("PAYMENT_RECORDED", "Recorded %s on %s".formatted(
                Kwacha.exact(request.amount()), application.getReference()), adminId, id);
        notifications.paymentReceived(application, loan, payment);
        if (loan.getOutstanding().signum() == 0) {
            application.changeStatus(ApplicationStatus.REPAID, null, admin);
        }
    }

    public void cancelPayment(Long id, Long paymentId, String reason, Long adminId) {
        Loan loan = lock(id);
        User admin = users.get(adminId);
        Payment payment = loan.cancelPayment(paymentId, reason.strip(), admin);
        LoanApplication application = loan.getApplication();
        audit.record("PAYMENT_CANCELLED", "Cancelled %s on %s".formatted(
                Kwacha.exact(payment.getAmount()), application.getReference()), adminId, id);
        notifications.paymentCancelled(application, loan, payment);
        if (application.getStatus() == ApplicationStatus.REPAID) {
            application.changeStatus(ApplicationStatus.PAID_OUT, "A payment was cancelled", admin);
        }
    }

    private void requireBetween(String field, LocalDate date, LocalDate earliest, String event) {
        if (date.isAfter(today())) {
            throw new InvalidFieldException(field, "This date is in the future");
        }
        if (date.isBefore(earliest)) {
            throw new InvalidFieldException(field, "This is before " + event);
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private Loan lock(Long id) {
        return loans.findForUpdate(id).orElseThrow(RepaymentService::notFound);
    }

    private static NotFoundException notFound() {
        return new NotFoundException("That loan does not exist.");
    }
}
