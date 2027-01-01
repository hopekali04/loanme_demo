package com.fintech.loanportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Enter your first name") @Size(max = 50, message = "Use 50 characters or fewer") String firstName,
        @NotBlank(message = "Enter your last name") @Size(max = 50, message = "Use 50 characters or fewer") String lastName,
        @Pattern(regexp = "^$|^(\\+265|0)\\d{7,9}$", message = "Enter a Malawi number, such as +265991234567") String phoneNumber) {
}
