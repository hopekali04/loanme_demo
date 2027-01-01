package com.fintech.loanportal.dto;

import com.fintech.loanportal.entity.LoanType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record QuoteRequest(
        @NotNull(message = "Choose a loan type") LoanType loanType,
        @NotNull(message = "Enter an amount") @Digits(integer = 12, fraction = 2, message = "Enter a valid amount")
        BigDecimal amount,
        @NotNull(message = "Choose a term") Integer termMonths) {
}
