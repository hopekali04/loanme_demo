package com.fintech.loanportal.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.fintech.loanportal.entity.Loan.InstalmentStatus;
import com.fintech.loanportal.service.LoanCalculator;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LoanTest {

    private static final LocalDate PAID_OUT = LocalDate.of(2026, 1, 31);

    private final Loan loan =
            new Loan(null, PAID_OUT, LoanCalculator.quote(new BigDecimal("300000"), new BigDecimal("36"), 3));

    @Test
    void dueDatesStayAtTheEndOfShortMonths() {
        assertThat(loan.progress(PAID_OUT)).extracting(row -> row.instalment().dueOn()).containsExactly(
                LocalDate.of(2026, 2, 28), LocalDate.of(2026, 3, 31), LocalDate.of(2026, 4, 30));
    }

    @Test
    void anInstalmentIsOverdueOnlyAfterItsDueDate() {
        assertThat(statuses(LocalDate.of(2026, 2, 28))).startsWith(InstalmentStatus.DUE);
        assertThat(statuses(LocalDate.of(2026, 3, 1))).startsWith(InstalmentStatus.OVERDUE, InstalmentStatus.DUE);
    }

    @Test
    void moneyPaysTheOldestInstalmentFirst() {
        // Each instalment is MK106,059.11, so this covers one and part of the next.
        pay("150000");
        var progress = loan.progress(LocalDate.of(2026, 4, 1));
        assertThat(progress.get(0).status()).isEqualTo(InstalmentStatus.PAID);
        assertThat(progress.get(1).status()).isEqualTo(InstalmentStatus.OVERDUE);
        assertThat(progress.get(1).paid()).isEqualByComparingTo("43940.89");
        assertThat(progress.get(2).paid()).isZero();
    }

    @Test
    void cancelledPaymentsDoNotCount() {
        pay("150000").cancel("Wrong loan", null);
        assertThat(loan.getPaid()).isZero();
        assertThat(loan.getOutstanding()).isEqualByComparingTo(loan.getTotal());
    }

    private Payment pay(String amount) {
        return loan.addPayment(new BigDecimal(amount), PAID_OUT, PaymentMethod.CASH, "R1", null);
    }

    private InstalmentStatus[] statuses(LocalDate today) {
        return loan.progress(today).stream().map(Loan.InstalmentProgress::status).toArray(InstalmentStatus[]::new);
    }
}
