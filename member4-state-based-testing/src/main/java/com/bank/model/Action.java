package com.bank.model;

/**
 * Operations a client can request from the dashboard.
 */
public enum Action {
    DEPOSIT("Deposit"),
    WITHDRAW("Withdraw"),
    TRANSFER("Transfer"),
    VIEW_STATEMENT("View Statement");

    private final String label;

    Action(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
