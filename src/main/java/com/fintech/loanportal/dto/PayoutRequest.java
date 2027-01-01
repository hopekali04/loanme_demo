package com.fintech.loanportal.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record PayoutRequest(@NotNull(message = "Enter the date the money was sent") LocalDate paidOutOn) {
}
