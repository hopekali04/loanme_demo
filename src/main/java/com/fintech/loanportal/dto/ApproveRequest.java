package com.fintech.loanportal.dto;

import jakarta.validation.constraints.Size;

public record ApproveRequest(@Size(max = 500, message = "Use 500 characters or fewer") String note) {
}
