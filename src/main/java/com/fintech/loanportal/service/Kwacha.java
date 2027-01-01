package com.fintech.loanportal.service;

import java.math.BigDecimal;
import java.util.Locale;

final class Kwacha {

    private Kwacha() {
    }

    static String whole(BigDecimal amount) {
        return String.format(Locale.UK, "MK%,.0f", amount);
    }

    static String exact(BigDecimal amount) {
        return String.format(Locale.UK, "MK%,.2f", amount);
    }
}
