package com.fintech.loanportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelPaymentRequest(
        @NotBlank(message = "Say why the payment is wrong") @Size(max = 200, message = "Use 200 characters or fewer")
        String reason) {
}
