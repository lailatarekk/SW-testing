package org.example;

public class AccountService {
    private final Account account;

    public AccountService(Account account) {
        this.account = account;
    }

    public boolean deposit(double amount) {
        return account.deposit(amount);
    }

    public boolean withdraw(double amount) {
        return account.withdraw(amount);
    }

    public double getBalance() {
        return account.getBalance();
    }

    public String getStatus() {
        return account.getStatus();
    }

    public void changeStatus(String newStatus) {
        account.setStatus(newStatus);
    }
}
