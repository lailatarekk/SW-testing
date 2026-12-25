package com.bank.model;

/**
 * Events (triggers) that move an account between states.
 */
public enum AccountEvent {
    VERIFY("Verify"),
    VIOLATION("Violation"),
    APPEAL("Appeal"),
    ADMIN_ACTION("AdminAction");

    private final String label;

    AccountEvent(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
