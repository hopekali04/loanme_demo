package com.fintech.loanportal.controller;

import com.fintech.loanportal.dto.LoanProductResponse;
import com.fintech.loanportal.dto.QuoteRequest;
import com.fintech.loanportal.service.LoanCalculator.Quote;
import com.fintech.loanportal.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Loans")
public class LoanController {

    private final LoanService loans;

    public LoanController(LoanService loans) {
        this.loans = loans;
    }

    @GetMapping("/products")
    @Operation(summary = "List loan types with their rates and limits")
    public List<LoanProductResponse> products() {
        return loans.products().stream().map(LoanProductResponse::from).toList();
    }

    @PostMapping("/calculate")
    @Operation(summary = "Work out the payments for a loan")
    public Quote calculate(@Valid @RequestBody QuoteRequest request) {
        return loans.quote(request);
    }
}
