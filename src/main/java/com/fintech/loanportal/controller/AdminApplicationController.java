package com.fintech.loanportal.controller;

import com.fintech.loanportal.dto.ApplicationDetail;
import com.fintech.loanportal.dto.ApplicationSummary;
import com.fintech.loanportal.dto.ApproveRequest;
import com.fintech.loanportal.dto.PageResponse;
import com.fintech.loanportal.dto.RejectRequest;
import com.fintech.loanportal.entity.ApplicationStatus;
import com.fintech.loanportal.security.CurrentUser;
import com.fintech.loanportal.security.UserPrincipal;
import com.fintech.loanportal.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/applications")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin: applications")
public class AdminApplicationController {

    private final LoanService loans;

    public AdminApplicationController(LoanService loans) {
        this.loans = loans;
    }

    @GetMapping
    @Operation(summary = "Search applications by applicant, email or reference")
    public PageResponse<ApplicationSummary> list(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String query,
            @ParameterObject @PageableDefault(size = 20, sort = "submittedAt", direction = Sort.Direction.DESC)
            Pageable page) {
        return PageResponse.of(loans.search(status, query, page), ApplicationSummary::from);
    }

    @GetMapping("/counts")
    @Operation(summary = "Count applications by status")
    public Map<ApplicationStatus, Long> counts() {
        return loans.countByStatus();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an application with the applicant and affordability check")
    public ApplicationDetail get(@PathVariable Long id) {
        return loans.get(id, ApplicationDetail::forAdmin);
    }

    @PostMapping("/{id}/review")
    @Operation(summary = "Mark an application as under review")
    public ApplicationDetail startReview(@PathVariable Long id, @CurrentUser UserPrincipal admin) {
        loans.startReview(id, admin.getId());
        return get(id);
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve an application")
    public ApplicationDetail approve(
            @PathVariable Long id, @Valid @RequestBody ApproveRequest request, @CurrentUser UserPrincipal admin) {
        loans.approve(id, request.note(), admin.getId());
        return get(id);
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject an application with a reason the applicant can read")
    public ApplicationDetail reject(
            @PathVariable Long id, @Valid @RequestBody RejectRequest request, @CurrentUser UserPrincipal admin) {
        loans.reject(id, request.reason(), admin.getId());
        return get(id);
    }
}
