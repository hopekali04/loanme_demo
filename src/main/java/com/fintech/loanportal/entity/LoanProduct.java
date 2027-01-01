package com.fintech.loanportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "loan_products")
public class LoanProduct {

    @Id
    @Enumerated(EnumType.STRING)
    private LoanType loanType;

    private String name;

    private String description;

    @Column(precision = 6, scale = 4)
    private BigDecimal annualRate;

    @Column(precision = 14, scale = 2)
    private BigDecimal minAmount;

    @Column(precision = 14, scale = 2)
    private BigDecimal maxAmount;

    private int minTermMonths;

    private int maxTermMonths;

    private int sortOrder;

    protected LoanProduct() {
    }

    public LoanType getLoanType() {
        return loanType;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAnnualRate() {
        return annualRate;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public BigDecimal getMaxAmount() {
        return maxAmount;
    }

    public int getMinTermMonths() {
        return minTermMonths;
    }

    public int getMaxTermMonths() {
        return maxTermMonths;
    }
}
