package com.fintech.loanportal.repository;

import com.fintech.loanportal.entity.Loan;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    Optional<Loan> findByIdAndApplicationUserId(Long id, Long userId);

    /** Two payments recorded together must not both fit under the same balance. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Loan l WHERE l.id = :id")
    Optional<Loan> findForUpdate(Long id);

    String ACTIVE = """
            WITH paid AS (
                SELECT loan_id, sum(amount) AS amount FROM loan_payments WHERE cancelled_at IS NULL GROUP BY loan_id
            ), schedule AS (
                SELECT loan_id, due_on, principal + interest AS payment,
                       sum(principal + interest) OVER (PARTITION BY loan_id ORDER BY number) AS due_by_then
                FROM loan_instalments
            ), balance AS (
                SELECT s.loan_id, sum(s.payment) - coalesce(max(p.amount), 0) AS outstanding,
                       min(s.due_on) FILTER (WHERE s.due_by_then > coalesce(p.amount, 0)) AS next_due_on,
                       greatest(coalesce(sum(s.payment) FILTER (WHERE s.due_on < :today), 0)
                                - coalesce(max(p.amount), 0), 0) AS overdue
                FROM schedule s LEFT JOIN paid p ON p.loan_id = s.loan_id
                GROUP BY s.loan_id
            ), active AS (
                SELECT a.id, a.amount, b.outstanding, b.next_due_on, b.overdue, t.name AS product_name,
                       u.first_name || ' ' || u.last_name AS borrower_name,
                       u.first_name || ' ' || u.last_name || ' ' || u.email || ' LN-' || lpad(a.id::text, 6, '0') AS search
                FROM balance b
                JOIN loan_applications a ON a.id = b.loan_id
                JOIN loan_products t ON t.loan_type = a.loan_type
                JOIN users u ON u.id = a.user_id
                WHERE a.status = 'PAID_OUT'
            )
            """;

    String MATCHES = " FROM active WHERE (NOT :overdueOnly OR overdue > 0)"
            + " AND position(lower(:query) IN lower(search)) > 0 ";

    @Query(nativeQuery = true,
            value = ACTIVE + "SELECT id, amount, outstanding, overdue, next_due_on AS nextDueOn,"
                    + " product_name AS productName, borrower_name AS borrowerName"
                    + MATCHES + "ORDER BY overdue DESC, next_due_on, id",
            countQuery = ACTIVE + "SELECT count(*)" + MATCHES)
    Page<ActiveLoan> findActive(LocalDate today, boolean overdueOnly, String query, Pageable page);

    interface ActiveLoan {
        Long getId();

        String getBorrowerName();

        String getProductName();

        BigDecimal getAmount();

        BigDecimal getOutstanding();

        BigDecimal getOverdue();

        LocalDate getNextDueOn();
    }
}
