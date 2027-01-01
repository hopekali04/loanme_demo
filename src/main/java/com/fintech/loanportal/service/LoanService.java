package com.fintech.loanportal.service;

import com.fintech.loanportal.dto.ApplyRequest;
import com.fintech.loanportal.dto.QuoteRequest;
import com.fintech.loanportal.entity.ApplicationStatus;
import com.fintech.loanportal.entity.LoanApplication;
import com.fintech.loanportal.entity.LoanProduct;
import com.fintech.loanportal.entity.LoanType;
import com.fintech.loanportal.entity.User;
import com.fintech.loanportal.exception.ConflictException;
import com.fintech.loanportal.exception.InvalidFieldException;
import com.fintech.loanportal.exception.NotFoundException;
import com.fintech.loanportal.notification.Notifications;
import com.fintech.loanportal.repository.LoanApplicationRepository;
import com.fintech.loanportal.repository.LoanProductRepository;
import com.fintech.loanportal.service.LoanCalculator.Quote;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LoanService {

    private final LoanApplicationRepository applications;
    private final LoanProductRepository products;
    private final UserService users;
    private final AuditService audit;
    private final Notifications notifications;

    public LoanService(
            LoanApplicationRepository applications,
            LoanProductRepository products,
            UserService users,
            AuditService audit,
            Notifications notifications) {
        this.applications = applications;
        this.products = products;
        this.users = users;
        this.audit = audit;
        this.notifications = notifications;
    }

    @Transactional(readOnly = true)
    public List<LoanProduct> products() {
        return products.findAllByOrderBySortOrder();
    }

    @Transactional(readOnly = true)
    public Quote quote(QuoteRequest request) {
        LoanProduct product = product(request.loanType());
        checkLimits(product, request.amount(), request.termMonths());
        return LoanCalculator.quote(request.amount(), product.getAnnualRate(), request.termMonths());
    }

    public LoanApplication apply(Long userId, ApplyRequest request) {
        LoanProduct product = product(request.loanType());
        checkLimits(product, request.amount(), request.termMonths());
        if (request.employmentStatus().hasEmployer() && isBlank(request.employerName())) {
            throw new InvalidFieldException("employerName", "Enter your employer's name");
        }

        LoanApplication application = new LoanApplication(
                users.get(userId),
                product,
                request.purpose().strip(),
                request.amount(),
                request.termMonths(),
                LoanCalculator.quote(request.amount(), product.getAnnualRate(), request.termMonths()));
        application.setFinances(
                request.netMonthlyIncome(),
                request.monthlyExpenses(),
                request.existingRepayments(),
                request.employmentStatus(),
                request.employmentStatus().hasEmployer() ? request.employerName().strip() : null);
        try {
            applications.saveAndFlush(application);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "You already have an open application for this type of loan. Withdraw it before applying again.");
        }
        audit.record("APPLICATION_SUBMITTED", "Submitted " + application.getReference(), userId, application.getId());
        notifications.applicationReceived(application);
        return application;
    }

    @Transactional(readOnly = true)
    public Page<LoanApplication> listForUser(Long userId, ApplicationStatus status, Pageable page) {
        return status == null
                ? applications.findByUserId(userId, page)
                : applications.findByUserIdAndStatus(userId, status, page);
    }

    @Transactional(readOnly = true)
    public Page<LoanApplication> search(ApplicationStatus status, String query, Pageable page) {
        return applications.search(status, query == null ? "" : query.strip(), page);
    }

    /** Runs the mapper inside the transaction so it can read lazy parts of the application. */
    @Transactional(readOnly = true)
    public <T> T getForUser(Long id, Long userId, Function<LoanApplication, T> mapper) {
        return mapper.apply(findForUser(id, userId));
    }

    @Transactional(readOnly = true)
    public <T> T get(Long id, Function<LoanApplication, T> mapper) {
        return mapper.apply(find(id));
    }

    public void withdraw(Long id, Long userId) {
        LoanApplication application = findForUser(id, userId);
        application.changeStatus(ApplicationStatus.WITHDRAWN, null, application.getUser());
        audit.record("APPLICATION_WITHDRAWN", "Withdrew " + application.getReference(), userId, id);
    }

    public void startReview(Long id, Long adminId) {
        decide(id, ApplicationStatus.UNDER_REVIEW, null, adminId, "APPLICATION_REVIEW_STARTED", "Started reviewing ");
    }

    public void approve(Long id, String note, Long adminId) {
        decide(id, ApplicationStatus.APPROVED, note, adminId, "APPLICATION_APPROVED", "Approved ");
        notifications.approved(find(id));
    }

    public void reject(Long id, String reason, Long adminId) {
        decide(id, ApplicationStatus.REJECTED, reason, adminId, "APPLICATION_REJECTED", "Rejected ");
        notifications.rejected(find(id));
    }

    @Transactional(readOnly = true)
    public Map<ApplicationStatus, Long> countByStatus() {
        return applications.countByStatus().stream()
                .collect(Collectors.toMap(row -> (ApplicationStatus) row[0], row -> (Long) row[1]));
    }

    private void decide(Long id, ApplicationStatus next, String note, Long adminId, String event, String verb) {
        LoanApplication application = find(id);
        User admin = users.get(adminId);
        application.changeStatus(next, isBlank(note) ? null : note.strip(), admin);
        audit.record(event, verb + application.getReference(), adminId, id);
    }

    private LoanApplication find(Long id) {
        return applications.findById(id).orElseThrow(LoanService::notFound);
    }

    private LoanApplication findForUser(Long id, Long userId) {
        return applications.findByIdAndUserId(id, userId).orElseThrow(LoanService::notFound);
    }

    private static NotFoundException notFound() {
        return new NotFoundException("That application does not exist.");
    }

    private LoanProduct product(LoanType type) {
        return products.findById(type).orElseThrow(() -> new NotFoundException("That loan type does not exist."));
    }

    private static void checkLimits(LoanProduct product, BigDecimal amount, int termMonths) {
        if (amount.compareTo(product.getMinAmount()) < 0 || amount.compareTo(product.getMaxAmount()) > 0) {
            throw new InvalidFieldException("amount", "Enter an amount from %s to %s".formatted(
                    Kwacha.whole(product.getMinAmount()), Kwacha.whole(product.getMaxAmount())));
        }
        if (termMonths < product.getMinTermMonths() || termMonths > product.getMaxTermMonths()) {
            throw new InvalidFieldException("termMonths", "Choose a term from %d to %d months".formatted(
                    product.getMinTermMonths(), product.getMaxTermMonths()));
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
