package com.bank.statebased;

import com.bank.controller.AccountController;
import com.bank.model.Account;
import com.bank.model.AccountState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Guard conditions inside the Verified state: even when the state allows an
 * operation, the amount/target guard must still hold. These are the
 * "self-loop" transitions of the Verified state (state does not change).
 */
@DisplayName("Guard conditions inside the Verified state")
@ExtendWith(ResultLogger.class)
class StateGuardConditionTest {

    private Account account;
    private AccountController controller;

    @BeforeEach
    void verifiedAccount() {
        account = new Account("123456789", "John Doe", 1000.0, AccountState.VERIFIED);
        controller = new AccountController(account);
    }

    @ParameterizedTest(name = "{0}: {1}({2}) in Verified -> success={3}, balance={4}")
    @CsvSource({
            "SG01, deposit,  0,      false, 1000.0",
            "SG02, deposit,  -50,    false, 1000.0",
            "SG03, deposit,  0.01,   true,  1000.01",
            "SG04, withdraw, 0,      false, 1000.0",
            "SG05, withdraw, -50,    false, 1000.0",
            "SG06, withdraw, 1000,   true,  0.0",
            "SG07, withdraw, 1000.01,false, 1000.0"
    })
    void amountGuards(String id, String op, double amount, boolean expected, double expectedBalance) {
        boolean result = op.equals("deposit") ? account.deposit(amount) : account.withdraw(amount);

        assertEquals(expected, result, id);
        assertEquals(expectedBalance, account.getBalance(), 0.001, id);
        assertEquals(AccountState.VERIFIED, account.getState(), id + ": guard failure must not change the state");
    }

    @Test
    @DisplayName("SG08: transfer guards - null target, self, zero, overdraft are rejected")
    void transferGuards() {
        Account target = new Account("987654321", "Jane Roe", 0.0, AccountState.VERIFIED);

        assertFalse(account.transfer(null, 10));
        assertFalse(account.transfer(account, 10));
        assertFalse(account.transfer(target, 0));
        assertFalse(account.transfer(target, 1000.01));
        assertEquals(1000.0, account.getBalance(), 0.001);
        assertEquals(0.0, target.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SG09: transfer to an Unverified target is rejected (target state is checked too)")
    void transferToUnverifiedTarget() {
        Account target = new Account("987654321", "Jane Roe", 0.0);

        assertFalse(account.transfer(target, 10));
        assertEquals("Transfer failed: target account is Unverified", controller.transfer(target, 10));
    }

    @Test
    @DisplayName("SG10: controller shows a validation message for each failed guard")
    void controllerGuardMessages() {
        Account target = new Account("987654321", "Jane Roe", 0.0, AccountState.VERIFIED);

        assertEquals("Deposit failed: amount must be positive", controller.deposit(0));
        assertEquals("Withdrawal failed: amount must be positive", controller.withdraw(-1));
        assertEquals("Withdrawal failed: insufficient balance", controller.withdraw(5000));
        assertEquals("Withdrawal successful", controller.withdraw(100));
        assertEquals("Transfer failed: unknown target account", controller.transfer(null, 10));
        assertEquals("Transfer failed: amount must be positive", controller.transfer(target, 0));
        assertEquals("Transfer failed: insufficient balance", controller.transfer(target, 5000));
        assertEquals("Transfer successful", controller.transfer(target, 100));
        assertEquals(800.0, account.getBalance(), 0.001);
        assertEquals(100.0, target.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SG12: controller refuses a transfer to the same account")
    void transferToSameAccount() {
        assertEquals("Transfer failed: cannot transfer to the same account", controller.transfer(account, 10));
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @ParameterizedTest(name = "{0}: amount {1} is not a valid number and is rejected everywhere")
    @CsvSource({
            "SG13, NaN",
            "SG14, Infinity"
    })
    void amountMustBeAFiniteNumber(String id, double amount) {
        Account target = new Account("987654321", "Jane Roe", 0.0, AccountState.VERIFIED);

        assertFalse(account.deposit(amount), id);
        assertFalse(account.withdraw(amount), id);
        assertFalse(account.transfer(target, amount), id);
        assertEquals("Deposit failed: amount must be a valid number", controller.deposit(amount), id);
        assertEquals("Withdrawal failed: amount must be a valid number", controller.withdraw(amount), id);
        assertEquals("Transfer failed: amount must be a valid number", controller.transfer(target, amount), id);
        assertEquals(1000.0, account.getBalance(), 0.001, id);
        assertEquals(0.0, target.getBalance(), 0.001, id);
    }

    @Test
    @DisplayName("SG11: an account cannot be created with a negative balance")
    void negativeInitialBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> new Account("1", "Bad", -1.0, AccountState.VERIFIED));
        assertEquals("123456789", account.getAccountNumber());
        assertEquals("John Doe", account.getClientName());
        assertEquals("Verified", account.getStatus());
    }
}
