package com.fintech.loanportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectRequest(
        @NotBlank(message = "Give the applicant a reason") @Size(max = 500, message = "Use 500 characters or fewer")
        String reason) {
}
