package com.fintech.loanportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotNull String token,
        @NotBlank(message = "Enter a new password") @Size(min = 8, max = 72, message = "Use 8 to 72 characters")
        String newPassword) {
}
