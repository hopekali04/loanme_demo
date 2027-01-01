package com.fintech.loanportal.repository;

import com.fintech.loanportal.entity.AuditLog;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("""
            SELECT a.id AS id, a.eventType AS eventType, a.eventDescription AS description,
                   a.applicationId AS applicationId, a.createdAt AS createdAt,
                   concat(u.firstName, ' ', u.lastName) AS actorName, u.email AS actorEmail
            FROM AuditLog a LEFT JOIN User u ON u.id = a.userId
            WHERE lower(concat(a.eventDescription, ' ', a.eventType, ' ', coalesce(u.firstName, ''), ' ',
                               coalesce(u.lastName, ''), ' ', coalesce(u.email, '')))
                  LIKE lower(concat('%', :query, '%'))
            ORDER BY a.createdAt DESC, a.id DESC
            """)
    Page<AuditEntry> search(String query, Pageable page);

    interface AuditEntry {
        Long getId();

        String getEventType();

        String getDescription();

        Long getApplicationId();

        Instant getCreatedAt();

        String getActorName();

        String getActorEmail();
    }
}
