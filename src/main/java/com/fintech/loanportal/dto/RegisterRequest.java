package com.fintech.loanportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Enter your first name") @Size(max = 50, message = "Use 50 characters or fewer") String firstName,
        @NotBlank(message = "Enter your last name") @Size(max = 50, message = "Use 50 characters or fewer") String lastName,
        @NotBlank(message = "Enter your email address") @Email(message = "Enter a valid email address")
        @Size(max = 100, message = "Use 100 characters or fewer") String email,
        // BCrypt ignores everything after 72 bytes.
        @NotBlank(message = "Enter a password") @Size(min = 8, max = 72, message = "Use 8 to 72 characters") String password) {
}
