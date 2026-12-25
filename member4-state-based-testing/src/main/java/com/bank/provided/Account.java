package com.bank.provided;

/**
 * The Account class exactly as given in the project handout (unchanged).
 * Kept so its state behaviour can be tested against the state diagram.
 */
public class Account {
    private double balance;
    private String status; // "Verified", "Suspended", "Closed"

    public Account(double initialBalance, String initialStatus) {
        this.balance = initialBalance;
        this.status = initialStatus;
    }

    public boolean deposit(double amount) {
        if (status.equals("Closed") || amount <= 0) return false;
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (status.equals("Closed") || status.equals("Suspended")) return false;
        if (amount > balance) return false;
        balance -= amount;
        return true;
    }

    public double getBalance() {
        return balance;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
