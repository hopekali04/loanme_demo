package com.fintech.loanportal.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Equal monthly payments on a reducing balance. */
public final class LoanCalculator {

    private static final BigDecimal MONTHS_PER_YEAR_PERCENT = BigDecimal.valueOf(1200);

    private LoanCalculator() {
    }

    public static Quote quote(BigDecimal amount, BigDecimal annualRate, int termMonths) {
        BigDecimal monthlyRate = annualRate.divide(MONTHS_PER_YEAR_PERCENT, MathContext.DECIMAL64);
        BigDecimal payment = monthlyPayment(amount, monthlyRate, termMonths);

        List<Instalment> schedule = new ArrayList<>(termMonths);
        BigDecimal balance = amount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalInterest = BigDecimal.ZERO;
        for (int number = 1; number <= termMonths; number++) {
            BigDecimal interest = balance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            // The last instalment clears whatever rounding has left on the balance.
            BigDecimal principal = number == termMonths ? balance : payment.subtract(interest);
            balance = balance.subtract(principal);
            totalInterest = totalInterest.add(interest);
            schedule.add(new Instalment(number, principal.add(interest), principal, interest, balance));
        }
        return new Quote(payment, totalInterest, amount.add(totalInterest), schedule);
    }

    private static BigDecimal monthlyPayment(BigDecimal amount, BigDecimal monthlyRate, int termMonths) {
        if (monthlyRate.signum() == 0) {
            return amount.divide(BigDecimal.valueOf(termMonths), 2, RoundingMode.HALF_UP);
        }
        BigDecimal growth = monthlyRate.add(BigDecimal.ONE).pow(termMonths, MathContext.DECIMAL64);
        return amount.multiply(monthlyRate).multiply(growth)
                .divide(growth.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
    }

    public record Quote(
            BigDecimal monthlyPayment, BigDecimal totalInterest, BigDecimal totalPayable, List<Instalment> schedule) {
    }

    public record Instalment(
            int number, BigDecimal payment, BigDecimal principal, BigDecimal interest, BigDecimal balance) {
    }
}
