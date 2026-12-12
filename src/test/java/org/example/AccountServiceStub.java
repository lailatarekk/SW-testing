package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * STUB: stands in for AccountService, the module BELOW TransactionProcessor
 * (and used by ClientController for the dashboard).
 *
 * It never touches an Account. It returns canned answers that a test sets up front
 * and records every call, so a test can force "the service refuses the deposit"
 * without needing a Closed account, and can check what was (or was not) called.
 */
public class AccountServiceStub extends AccountService {

    // ---- canned answers ----
    public boolean depositResult = true;
    public boolean withdrawResult = true;
    public double balance = 0.0;
    public String status = "Verified";

    // ---- recorded calls ----
    public final List<Double> depositCalls = new ArrayList<>();
    public final List<Double> withdrawCalls = new ArrayList<>();
    public final List<String> statusChanges = new ArrayList<>();
    public int getBalanceCalls = 0;
    public int getStatusCalls = 0;

    public AccountServiceStub() {
        super(new Account(0, "Verified"));
    }

    @Override
    public boolean deposit(double amount) {
        depositCalls.add(amount);
        return depositResult;
    }

    @Override
    public boolean withdraw(double amount) {
        withdrawCalls.add(amount);
        return withdrawResult;
    }

    @Override
    public double getBalance() {
        getBalanceCalls++;
        return balance;
    }

    @Override
    public String getStatus() {
        getStatusCalls++;
        return status;
    }

    @Override
    public void changeStatus(String newStatus) {
        statusChanges.add(newStatus);
        status = newStatus;
    }

    public int totalCalls() {
        return depositCalls.size() + withdrawCalls.size() + statusChanges.size()
                + getBalanceCalls + getStatusCalls;
    }
    //after doc
    public void reset() {
        depositResult = true;
        withdrawResult = true;
        balance = 0.0;
        status = "Verified";
        depositCalls.clear();
        withdrawCalls.clear();
        statusChanges.clear();
        getBalanceCalls = 0;
        getStatusCalls = 0;
    }
}
