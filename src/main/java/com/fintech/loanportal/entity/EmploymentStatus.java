package com.fintech.loanportal.entity;

public enum EmploymentStatus {
    EMPLOYED_FULL_TIME,
    EMPLOYED_PART_TIME,
    SELF_EMPLOYED,
    RETIRED,
    STUDENT,
    UNEMPLOYED;

    public boolean hasEmployer() {
        return this == EMPLOYED_FULL_TIME || this == EMPLOYED_PART_TIME;
    }
}
