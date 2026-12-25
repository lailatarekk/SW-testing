package com.bank.controller;

import com.bank.model.Account;
import com.bank.model.AccountEvent;
import com.bank.model.AccountState;
import com.bank.model.Action;

/**
 * Sits between the dashboard GUI and the Account. It validates the request,
 * calls the Account, and turns the result into the message shown in the
 * notification box. It also tells the GUI which buttons to enable.
 */
public class AccountController {

    private final Account account;

    public AccountController(Account account) {
        this.account = account;
    }

    public Account getAccount() {
        return account;
    }

    /** Used by the GUI to enable or disable each operation button. */
    public boolean isButtonEnabled(Action action) {
        return account.canPerform(action);
    }

    /** Used by the admin panel to enable or disable each lifecycle event button. */
    public boolean isEventEnabled(AccountEvent event) {
        return com.bank.model.AccountStateMachine.isLegal(account.getState(), event);
    }

    public String deposit(double amount) {
        if (!account.canPerform(Action.DEPOSIT)) return blocked(Action.DEPOSIT);
        if (!Double.isFinite(amount)) return "Deposit failed: amount must be a valid number";
        if (amount <= 0) return "Deposit failed: amount must be positive";
        account.deposit(amount);
        return "Deposit successful";
    }

    public String withdraw(double amount) {
        if (!account.canPerform(Action.WITHDRAW)) return blocked(Action.WITHDRAW);
        if (!Double.isFinite(amount)) return "Withdrawal failed: amount must be a valid number";
        if (amount <= 0) return "Withdrawal failed: amount must be positive";
        if (amount > account.getBalance()) return "Withdrawal failed: insufficient balance";
        account.withdraw(amount);
        return "Withdrawal successful";
    }

    public String transfer(Account target, double amount) {
        if (!account.canPerform(Action.TRANSFER)) return blocked(Action.TRANSFER);
        if (target == null) return "Transfer failed: unknown target account";
        if (target == account) return "Transfer failed: cannot transfer to the same account";
        if (!target.canPerform(Action.DEPOSIT)) {
            return "Transfer failed: target account is " + target.getStatus();
        }
        if (!Double.isFinite(amount)) return "Transfer failed: amount must be a valid number";
        if (amount <= 0) return "Transfer failed: amount must be positive";
        if (amount > account.getBalance()) return "Transfer failed: insufficient balance";
        account.transfer(target, amount);
        return "Transfer successful";
    }

    public String fire(AccountEvent event) {
        AccountState before = account.getState();
        if (account.handle(event)) {
            return event.label() + ": " + before.label() + " -> " + account.getStatus();
        }
        return "Illegal transition: " + event.label() + " is not allowed when " + before.label();
    }

    private String blocked(Action action) {
        return action.label() + " not allowed: account is " + account.getStatus();
    }
}
