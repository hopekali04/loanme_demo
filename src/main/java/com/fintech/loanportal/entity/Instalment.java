package com.fintech.loanportal.entity;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable
public record Instalment(int number, LocalDate dueOn, BigDecimal principal, BigDecimal interest) {

    public BigDecimal payment() {
        return principal.add(interest);
    }
}
