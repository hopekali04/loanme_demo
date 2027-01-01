package com.fintech.loanportal.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fintech.loanportal.service.LoanCalculator.Instalment;
import com.fintech.loanportal.service.LoanCalculator.Quote;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LoanCalculatorTest {

    @Test
    void matchesAHandCheckedLoan() {
        // 1,000,000 at 3% a month for 12 months
        Quote quote = LoanCalculator.quote(new BigDecimal("1000000"), new BigDecimal("36"), 12);

        assertThat(quote.monthlyPayment()).isEqualByComparingTo("100462.09");
        assertThat(quote.schedule().get(0).interest()).isEqualByComparingTo("30000.00");
        assertThat(quote.schedule().get(0).principal()).isEqualByComparingTo("70462.09");
    }

    @ParameterizedTest
    @CsvSource({"100000, 36, 3", "9999999.99, 36, 36", "50000000, 35, 60", "50000000, 30, 240", "120000, 0, 7"})
    void scheduleAlwaysClearsTheBalance(BigDecimal amount, BigDecimal rate, int months) {
        Quote quote = LoanCalculator.quote(amount, rate, months);

        assertThat(quote.schedule()).hasSize(months);
        assertThat(quote.schedule().get(months - 1).balance()).isEqualByComparingTo("0");
        assertThat(quote.schedule().stream().map(Instalment::principal).reduce(BigDecimal.ZERO, BigDecimal::add))
                .isEqualByComparingTo(amount);
        assertThat(quote.schedule().stream().map(Instalment::payment).reduce(BigDecimal.ZERO, BigDecimal::add))
                .isEqualByComparingTo(quote.totalPayable());
        // Rounding may only move the last payment, and only slightly.
        assertThat(quote.schedule().get(months - 1).payment().subtract(quote.monthlyPayment()).abs())
                .isLessThan(new BigDecimal("10"));
    }
}
