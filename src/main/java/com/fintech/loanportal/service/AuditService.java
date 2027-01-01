package com.fintech.loanportal.service;

import com.fintech.loanportal.entity.AuditLog;
import com.fintech.loanportal.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository logs;

    public AuditService(AuditLogRepository logs) {
        this.logs = logs;
    }

    public void record(String eventType, String description, Long actorId) {
        logs.save(new AuditLog(eventType, description, actorId));
    }
}
