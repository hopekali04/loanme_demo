package com.fintech.loanportal.controller;

import com.fintech.loanportal.dto.ApplicationDetail;
import com.fintech.loanportal.dto.ApplicationSummary;
import com.fintech.loanportal.dto.ApplyRequest;
import com.fintech.loanportal.dto.LoanResponse;
import com.fintech.loanportal.dto.PageResponse;
import com.fintech.loanportal.entity.ApplicationStatus;
import com.fintech.loanportal.entity.LoanApplication;
import com.fintech.loanportal.security.CurrentUser;
import com.fintech.loanportal.security.UserPrincipal;
import com.fintech.loanportal.service.LoanService;
import com.fintech.loanportal.service.RepaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
@PreAuthorize("hasRole('USER')")
@Tag(name = "Applications")
public class ApplicationController {

    private final LoanService loans;
    private final RepaymentService repayments;

    public ApplicationController(LoanService loans, RepaymentService repayments) {
        this.loans = loans;
        this.repayments = repayments;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Apply for a loan")
    public ApplicationDetail apply(@Valid @RequestBody ApplyRequest request, @CurrentUser UserPrincipal user) {
        LoanApplication application = loans.apply(user.getId(), request);
        return get(application.getId(), user);
    }

    @GetMapping
    @Operation(summary = "List your applications")
    public PageResponse<ApplicationSummary> list(
            @RequestParam(required = false) ApplicationStatus status,
            @ParameterObject @PageableDefault(size = 20, sort = "submittedAt", direction = Sort.Direction.DESC)
            Pageable page,
            @CurrentUser UserPrincipal user) {
        return PageResponse.of(loans.listForUser(user.getId(), status, page), ApplicationSummary::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one of your applications with its history")
    public ApplicationDetail get(@PathVariable Long id, @CurrentUser UserPrincipal user) {
        return loans.getForUser(id, user.getId(), ApplicationDetail::forBorrower);
    }

    @GetMapping("/{id}/loan")
    @Operation(summary = "Get the schedule, balance and payments of a loan that was paid out")
    public LoanResponse loan(@PathVariable Long id, @CurrentUser UserPrincipal user) {
        return repayments.getForUser(id, user.getId());
    }

    @PostMapping("/{id}/withdraw")
    @Operation(summary = "Withdraw an application that has not been decided")
    public ApplicationDetail withdraw(@PathVariable Long id, @CurrentUser UserPrincipal user) {
        loans.withdraw(id, user.getId());
        return get(id, user);
    }
}
