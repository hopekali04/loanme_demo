package com.fintech.loanportal.service;

import com.fintech.loanportal.entity.EmploymentStatus;
import com.fintech.loanportal.entity.LoanApplication;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Points a reviewer at the parts of an application that need attention. It never decides. */
public final class AffordabilityCheck {

    public static final BigDecimal MAX_REPAYMENT_RATIO = new BigDecimal("0.30");

    private AffordabilityCheck() {
    }

    public static List<String> concerns(LoanApplication application) {
        List<String> concerns = new ArrayList<>();
        BigDecimal ratio = application.getRepaymentRatio();
        if (ratio.compareTo(MAX_REPAYMENT_RATIO) > 0) {
            concerns.add("Repayments would take %s%% of net income. The limit is 30%%.".formatted(
                    ratio.movePointRight(2).setScale(0, RoundingMode.CEILING)));
        }
        if (application.getLeftAfterCosts().signum() < 0) {
            concerns.add("Expenses and repayments are higher than net income.");
        }
        if (application.getEmploymentStatus() == EmploymentStatus.UNEMPLOYED) {
            concerns.add("The applicant has no current employment.");
        }
        return concerns;
    }
}
