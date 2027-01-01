package com.fintech.loanportal.exception;

/** A rule that bean validation cannot express, reported against a single form field. */
public class InvalidFieldException extends RuntimeException {

    private final String field;

    public InvalidFieldException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
