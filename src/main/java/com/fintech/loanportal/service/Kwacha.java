package com.fintech.loanportal.service;

import java.math.BigDecimal;
import java.util.Locale;

public final class Kwacha {

    private Kwacha() {
    }

    public static String whole(BigDecimal amount) {
        return String.format(Locale.UK, "MK%,.0f", amount);
    }

    public static String exact(BigDecimal amount) {
        return String.format(Locale.UK, "MK%,.2f", amount);
    }
}
