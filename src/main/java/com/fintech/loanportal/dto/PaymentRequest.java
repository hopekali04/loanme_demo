package com.fintech.loanportal.dto;

import com.fintech.loanportal.entity.PaymentMethod;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentRequest(
        @NotNull(message = "Enter the amount received") @Positive(message = "Enter an amount above zero")
        @Digits(integer = 12, fraction = 2, message = "Enter an amount with at most two decimals")
        BigDecimal amount,
        @NotNull(message = "Enter the date of the payment") LocalDate paidOn,
        @NotNull(message = "Choose how it was paid") PaymentMethod method,
        @NotBlank(message = "Enter the receipt or transaction number")
        @Size(max = 50, message = "Use 50 characters or fewer")
        String reference) {
}
