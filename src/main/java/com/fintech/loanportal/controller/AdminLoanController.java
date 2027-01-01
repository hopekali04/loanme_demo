package com.fintech.loanportal.controller;

import com.fintech.loanportal.dto.CancelPaymentRequest;
import com.fintech.loanportal.dto.LoanResponse;
import com.fintech.loanportal.dto.PageResponse;
import com.fintech.loanportal.dto.PaymentRequest;
import com.fintech.loanportal.dto.PayoutRequest;
import com.fintech.loanportal.repository.LoanRepository.ActiveLoan;
import com.fintech.loanportal.security.CurrentUser;
import com.fintech.loanportal.security.UserPrincipal;
import com.fintech.loanportal.service.RepaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.function.Function;
import org.springframework.data.domain.PageRequest;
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
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin: loans and payments", description = "Records money sent and received. Nothing here moves money.")
public class AdminLoanController {

    private static final int PAGE_SIZE = 20;

    private final RepaymentService repayments;

    public AdminLoanController(RepaymentService repayments) {
        this.repayments = repayments;
    }

    @GetMapping("/loans")
    @Operation(summary = "List loans being repaid, most overdue first")
    public PageResponse<ActiveLoan> list(
            @RequestParam(defaultValue = "false") boolean overdue,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page) {
        return PageResponse.of(
                repayments.listActive(overdue, query, PageRequest.of(Math.max(page, 0), PAGE_SIZE)),
                Function.identity());
    }

    @GetMapping("/applications/{id}/loan")
    @Operation(summary = "Get the schedule, balance and payments of a loan")
    public LoanResponse get(@PathVariable Long id) {
        return repayments.get(id);
    }

    @PostMapping("/applications/{id}/loan")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record that an approved loan was paid out")
    public LoanResponse payOut(
            @PathVariable Long id, @Valid @RequestBody PayoutRequest request, @CurrentUser UserPrincipal admin) {
        repayments.payOut(id, request.paidOutOn(), admin.getId());
        return get(id);
    }

    @PostMapping("/applications/{id}/loan/payments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record a payment from the borrower")
    public LoanResponse recordPayment(
            @PathVariable Long id, @Valid @RequestBody PaymentRequest request, @CurrentUser UserPrincipal admin) {
        repayments.recordPayment(id, request, admin.getId());
        return get(id);
    }

    @PostMapping("/applications/{id}/loan/payments/{paymentId}/cancel")
    @Operation(summary = "Cancel a payment that was recorded by mistake")
    public LoanResponse cancelPayment(
            @PathVariable Long id,
            @PathVariable Long paymentId,
            @Valid @RequestBody CancelPaymentRequest request,
            @CurrentUser UserPrincipal admin) {
        repayments.cancelPayment(id, paymentId, request.reason(), admin.getId());
        return get(id);
    }
}
