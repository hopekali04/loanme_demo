package com.fintech.loanportal.controller;

import com.fintech.loanportal.dto.PageResponse;
import com.fintech.loanportal.repository.AuditLogRepository.AuditEntry;
import com.fintech.loanportal.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.function.Function;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/audit-logs")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin: audit log")
public class AdminAuditController {

    private static final int PAGE_SIZE = 25;

    private final AuditService audit;

    public AdminAuditController(AuditService audit) {
        this.audit = audit;
    }

    @GetMapping
    @Operation(summary = "Search recorded activity, newest first")
    public PageResponse<AuditEntry> list(
            @RequestParam(required = false) String query, @RequestParam(defaultValue = "0") int page) {
        return PageResponse.of(
                audit.search(query, PageRequest.of(Math.max(page, 0), PAGE_SIZE)), Function.identity());
    }
}
