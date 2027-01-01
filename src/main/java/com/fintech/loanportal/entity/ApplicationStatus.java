package com.fintech.loanportal.entity;

public enum ApplicationStatus {
    SUBMITTED,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    WITHDRAWN;

    public boolean canBecome(ApplicationStatus next) {
        return switch (this) {
            case SUBMITTED -> next == UNDER_REVIEW || next == APPROVED || next == REJECTED || next == WITHDRAWN;
            case UNDER_REVIEW -> next == APPROVED || next == REJECTED || next == WITHDRAWN;
            case APPROVED, REJECTED, WITHDRAWN -> false;
        };
    }

    public boolean isOpen() {
        return this == SUBMITTED || this == UNDER_REVIEW;
    }

    public String label() {
        return name().toLowerCase().replace('_', ' ');
    }
}
