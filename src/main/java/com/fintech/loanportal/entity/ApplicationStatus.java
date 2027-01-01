package com.fintech.loanportal.entity;

public enum ApplicationStatus {
    SUBMITTED,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    WITHDRAWN,
    PAID_OUT,
    REPAID;

    public boolean canBecome(ApplicationStatus next) {
        return switch (this) {
            case SUBMITTED -> next == UNDER_REVIEW || next == APPROVED || next == REJECTED || next == WITHDRAWN;
            case UNDER_REVIEW -> next == APPROVED || next == REJECTED || next == WITHDRAWN;
            case APPROVED, REPAID -> next == PAID_OUT;
            case PAID_OUT -> next == REPAID;
            case REJECTED, WITHDRAWN -> false;
        };
    }

    public boolean isOpen() {
        return this == SUBMITTED || this == UNDER_REVIEW;
    }

    public String label() {
        return name().toLowerCase().replace('_', ' ');
    }
}
