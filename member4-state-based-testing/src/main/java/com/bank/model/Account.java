package com.bank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bank account whose behaviour depends on its lifecycle state.
 * Extends the provided Account class with explicit, validated state transitions.
 */
public class Account {

    private final String accountNumber;
    private final String clientName;
    private double balance;
    private AccountState state;
    private final List<String> statement = new ArrayList<>();

    public Account(String accountNumber, String clientName, double initialBalance, AccountState initialState) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.accountNumber = accountNumber;
        this.clientName = clientName;
        this.balance = initialBalance;
        this.state = initialState;
    }

    /** New clients start Unverified (initial state of the diagram). */
    public Account(String accountNumber, String clientName, double initialBalance) {
        this(accountNumber, clientName, initialBalance, AccountState.UNVERIFIED);
    }

    // ---------------------------------------------------------------- transitions

    /**
     * Fires a lifecycle event.
     *
     * @return true if the transition is legal and was applied; false otherwise
     *         (the state is left unchanged).
     */
    public boolean handle(AccountEvent event) {
        return AccountStateMachine.next(state, event)
                .map(target -> {
                    statement.add("STATE " + state.label() + " -" + event.label() + "-> " + target.label());
                    state = target;
                    return true;
                })
                .orElse(false);
    }

    public boolean verify()      { return handle(AccountEvent.VERIFY); }
    public boolean violation()   { return handle(AccountEvent.VIOLATION); }
    public boolean appeal()      { return handle(AccountEvent.APPEAL); }
    public boolean adminClose()  { return handle(AccountEvent.ADMIN_ACTION); }

    // ---------------------------------------------------------------- operations

    public boolean canPerform(Action action) {
        return AccountStateMachine.isAllowed(state, action);
    }

    /** Refuses zero, negative and NaN amounts (NaN > 0 is false). isFinite also refuses Infinity. */
    private static boolean isValidAmount(double amount) {
        return Double.isFinite(amount) && amount > 0;
    }

    public boolean deposit(double amount) {
        if (!canPerform(Action.DEPOSIT) || !isValidAmount(amount)) return false;
        balance += amount;
        statement.add(String.format("DEPOSIT  +%.2f  balance=%.2f", amount, balance));
        return true;
    }

    public boolean withdraw(double amount) {
        if (!canPerform(Action.WITHDRAW) || !isValidAmount(amount)) return false;
        if (amount > balance) return false;
        balance -= amount;
        statement.add(String.format("WITHDRAW -%.2f  balance=%.2f", amount, balance));
        return true;
    }

    /**
     * Moves money to another account. Both the source state (Transfer allowed)
     * and the target state (Deposit allowed) are checked; nothing changes on failure.
     */
    public boolean transfer(Account target, double amount) {
        if (target == null || target == this) return false;
        if (!canPerform(Action.TRANSFER) || !target.canPerform(Action.DEPOSIT)) return false;
        if (!isValidAmount(amount) || amount > balance) return false;
        balance -= amount;
        target.balance += amount;
        statement.add(String.format("TRANSFER -%.2f to %s  balance=%.2f", amount, target.accountNumber, balance));
        target.statement.add(String.format("TRANSFER +%.2f from %s  balance=%.2f", amount, accountNumber, target.balance));
        return true;
    }

    /** View Statement is allowed in every state ("View only"). */
    public List<String> viewStatement() {
        return Collections.unmodifiableList(statement);
    }

    // ---------------------------------------------------------------- getters

    public double getBalance()        { return balance; }
    public AccountState getState()    { return state; }
    public String getStatus()         { return state.label(); }
    public String getAccountNumber()  { return accountNumber; }
    public String getClientName()     { return clientName; }
}
