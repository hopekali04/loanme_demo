package com.fintech.loanportal.dto;

import com.fintech.loanportal.entity.EmploymentStatus;
import com.fintech.loanportal.entity.LoanType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ApplyRequest(
        @NotNull(message = "Choose a loan type") LoanType loanType,
        @NotNull(message = "Enter an amount") @Digits(integer = 12, fraction = 2, message = "Enter a valid amount")
        BigDecimal amount,
        @NotNull(message = "Choose a term") Integer termMonths,
        @NotBlank(message = "Tell us what the loan is for") @Size(max = 200, message = "Use 200 characters or fewer")
        String purpose,
        @NotNull(message = "Choose your employment status") EmploymentStatus employmentStatus,
        @Size(max = 100, message = "Use 100 characters or fewer") String employerName,
        @NotNull(message = "Enter your monthly take-home pay") @Positive(message = "Enter an amount above zero")
        @Digits(integer = 12, fraction = 2, message = "Enter a valid amount") BigDecimal netMonthlyIncome,
        @NotNull(message = "Enter your monthly expenses") @PositiveOrZero(message = "Enter zero or more")
        @Digits(integer = 12, fraction = 2, message = "Enter a valid amount") BigDecimal monthlyExpenses,
        @NotNull(message = "Enter your other loan repayments, or 0") @PositiveOrZero(message = "Enter zero or more")
        @Digits(integer = 12, fraction = 2, message = "Enter a valid amount") BigDecimal existingRepayments) {
}
