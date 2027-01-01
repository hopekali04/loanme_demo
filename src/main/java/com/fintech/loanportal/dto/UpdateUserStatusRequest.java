package com.fintech.loanportal.dto;

import com.fintech.loanportal.entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(@NotNull(message = "Choose a status") UserStatus status) {
}
