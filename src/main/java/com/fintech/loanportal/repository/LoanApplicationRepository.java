package com.fintech.loanportal.repository;

import com.fintech.loanportal.entity.ApplicationStatus;
import com.fintech.loanportal.entity.LoanApplication;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    @EntityGraph(attributePaths = {"user", "product"})
    Page<LoanApplication> findByUserId(Long userId, Pageable page);

    @EntityGraph(attributePaths = {"user", "product"})
    Page<LoanApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status, Pageable page);

    Optional<LoanApplication> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = {"user", "product"})
    @Query("""
            SELECT a FROM LoanApplication a JOIN a.user u
            WHERE (:status IS NULL OR a.status = :status)
              AND lower(concat(u.firstName, ' ', u.lastName, ' ', u.email, ' LN-', lpad(cast(a.id AS string), 6, '0')))
                  LIKE lower(concat('%', :query, '%'))
            """)
    Page<LoanApplication> search(ApplicationStatus status, String query, Pageable page);

    @Query("SELECT a.status, count(a) FROM LoanApplication a GROUP BY a.status")
    List<Object[]> countByStatus();
}
