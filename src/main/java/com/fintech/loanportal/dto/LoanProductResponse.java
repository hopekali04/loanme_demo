package com.fintech.loanportal.dto;

import com.fintech.loanportal.entity.LoanProduct;
import com.fintech.loanportal.entity.LoanType;
import java.math.BigDecimal;

public record LoanProductResponse(
        LoanType loanType,
        String name,
        String description,
        BigDecimal annualRate,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        int minTermMonths,
        int maxTermMonths) {

    public static LoanProductResponse from(LoanProduct product) {
        return new LoanProductResponse(
                product.getLoanType(),
                product.getName(),
                product.getDescription(),
                product.getAnnualRate(),
                product.getMinAmount(),
                product.getMaxAmount(),
                product.getMinTermMonths(),
                product.getMaxTermMonths());
    }
}
