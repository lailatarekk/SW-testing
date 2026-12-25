package com.bank.model;

/**
 * The four client/account states from the Account Lifecycle state diagram.
 */
public enum AccountState {
    UNVERIFIED("Unverified"),
    VERIFIED("Verified"),
    SUSPENDED("Suspended"),
    CLOSED("Closed");

    private final String label;

    AccountState(String label) {
        this.label = label;
    }

    /** Text shown on the GUI status label. */
    public String label() {
        return label;
    }

    /** Closed is the final state: no event can leave it. */
    public boolean isFinal() {
        return this == CLOSED;
    }
}
