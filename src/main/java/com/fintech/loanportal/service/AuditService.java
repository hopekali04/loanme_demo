package com.fintech.loanportal.service;

import com.fintech.loanportal.entity.AuditLog;
import com.fintech.loanportal.repository.AuditLogRepository;
import com.fintech.loanportal.repository.AuditLogRepository.AuditEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository logs;

    public AuditService(AuditLogRepository logs) {
        this.logs = logs;
    }

    public void record(String eventType, String description, Long actorId) {
        record(eventType, description, actorId, null);
    }

    public void record(String eventType, String description, Long actorId, Long applicationId) {
        logs.save(new AuditLog(eventType, description, actorId, applicationId));
    }

    public Page<AuditEntry> search(String query, Pageable page) {
        return logs.search(query == null ? "" : query.strip(), page);
    }
}
