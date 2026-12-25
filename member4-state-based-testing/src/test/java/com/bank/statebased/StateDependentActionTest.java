package com.bank.statebased;

import com.bank.model.Account;
import com.bank.model.AccountState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * State-dependent feature access: each operation is executed in each state and the
 * result plus the balance afterwards are checked (4 states x 4 actions = 16 cases).
 * Start balance is always 1000.00; the operation amount is 100.00.
 */
@DisplayName("State-dependent actions (4 states x 4 actions)")
@ExtendWith(ResultLogger.class)
class StateDependentActionTest {

    private static final double START = 1000.0;
    private static final double AMOUNT = 100.0;

    @ParameterizedTest(name = "{0}: Deposit 100 in {1} -> success={2}, balance={3}")
    @CsvSource({
            "SA01, UNVERIFIED, false, 1000.0",
            "SA02, VERIFIED,   true,  1100.0",
            "SA03, SUSPENDED,  true,  1100.0",
            "SA04, CLOSED,     false, 1000.0"
    })
    void depositInEachState(String id, AccountState state, boolean expected, double expectedBalance) {
        Account account = new Account("123456789", "John Doe", START, state);

        assertEquals(expected, account.deposit(AMOUNT), id);
        assertEquals(expectedBalance, account.getBalance(), 0.001, id + " balance");
        assertEquals(state, account.getState(), id + ": an operation must not change the state");
    }

    @ParameterizedTest(name = "{0}: Withdraw 100 in {1} -> success={2}, balance={3}")
    @CsvSource({
            "SA05, UNVERIFIED, false, 1000.0",
            "SA06, VERIFIED,   true,  900.0",
            "SA07, SUSPENDED,  false, 1000.0",
            "SA08, CLOSED,     false, 1000.0"
    })
    void withdrawInEachState(String id, AccountState state, boolean expected, double expectedBalance) {
        Account account = new Account("123456789", "John Doe", START, state);

        assertEquals(expected, account.withdraw(AMOUNT), id);
        assertEquals(expectedBalance, account.getBalance(), 0.001, id + " balance");
        assertEquals(state, account.getState(), id);
    }

    @ParameterizedTest(name = "{0}: Transfer 100 from {1} to a Verified account -> success={2}, balance={3}")
    @CsvSource({
            "SA09, UNVERIFIED, false, 1000.0, 500.0",
            "SA10, VERIFIED,   true,  900.0,  600.0",
            "SA11, SUSPENDED,  false, 1000.0, 500.0",
            "SA12, CLOSED,     false, 1000.0, 500.0"
    })
    void transferInEachState(String id, AccountState state, boolean expected,
                             double expectedSource, double expectedTarget) {
        Account source = new Account("123456789", "John Doe", START, state);
        Account target = new Account("987654321", "Jane Roe", 500.0, AccountState.VERIFIED);

        assertEquals(expected, source.transfer(target, AMOUNT), id);
        assertEquals(expectedSource, source.getBalance(), 0.001, id + " source balance");
        assertEquals(expectedTarget, target.getBalance(), 0.001, id + " target balance");
    }

    @ParameterizedTest(name = "{0}: View Statement in {1} -> allowed, balance unchanged")
    @CsvSource({
            "SA13, UNVERIFIED",
            "SA14, VERIFIED",
            "SA15, SUSPENDED",
            "SA16, CLOSED"
    })
    void viewStatementInEachState(String id, AccountState state) {
        Account account = new Account("123456789", "John Doe", START, state);

        assertTrue(account.canPerform(com.bank.model.Action.VIEW_STATEMENT), id);
        assertNotNull(account.viewStatement(), id);
        assertEquals(START, account.getBalance(), 0.001, id);
        assertEquals(state, account.getState(), id);
    }
}
