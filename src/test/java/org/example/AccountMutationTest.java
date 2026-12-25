package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Mutation testing suite for Account.deposit() and Account.withdraw().
 *
 * The same tests run on the original Account and on every mutant in mutation-testing/mutants.
 * A mutant is killed when at least one test fails on it.
 *
 * MT-01..MT-09 are the cases the project asks for (Mutation Testing, Task 1).
 * MT-10..MT-14 are extra cases: withdrawal of zero or less, and the Unverified and Suspended states.
 *
 * Every test checks the returned value and the balance after the operation.
 */
public class AccountMutationTest {

    private static final double DELTA = 0.001;

    private Account account;

    @BeforeEach
    public void setUp() {
        account = new Account(1000.0, "Verified");
    }

    // ---------- A. Cases required by the project ----------

    @Test // MT-01
    public void validDeposit() {
        assertTrue(account.deposit(100));
        assertEquals(1100, account.getBalance(), DELTA);
    }

    @Test // MT-02
    public void validWithdrawal() {
        assertTrue(account.withdraw(100));
        assertEquals(900, account.getBalance(), DELTA);
    }

    @Test // MT-03
    public void zeroDeposit() {
        assertFalse(account.deposit(0));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-04
    public void negativeDeposit() {
        assertFalse(account.deposit(-50));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-05
    public void withdrawMoreThanBalance() {
        assertFalse(account.withdraw(1001));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-06
    public void withdrawFromSuspendedAccount() {
        account.setStatus("Suspended");
        assertFalse(account.withdraw(100));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-07
    public void depositIntoClosedAccount() {
        account.setStatus("Closed");
        assertFalse(account.deposit(100));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-08
    public void withdrawFromClosedAccount() {
        account.setStatus("Closed");
        assertFalse(account.withdraw(100));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-09
    public void withdrawExactBalance() {
        assertTrue(account.withdraw(1000));
        assertEquals(0, account.getBalance(), DELTA);
    }

    // ---------- B. Extra cases ----------

    @Test // MT-10
    public void zeroWithdrawal() {
        assertFalse(account.withdraw(0));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-11
    public void negativeWithdrawal() {
        assertFalse(account.withdraw(-50));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-12
    public void depositIntoUnverifiedAccount() {
        account.setStatus("Unverified");
        assertFalse(account.deposit(100));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-13
    public void withdrawFromUnverifiedAccount() {
        account.setStatus("Unverified");
        assertFalse(account.withdraw(100));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // MT-14
    public void depositIntoSuspendedAccountIsAllowed() {
        // Team rule R5: Suspended locks withdrawals and transfers only.
        account.setStatus("Suspended");
        assertTrue(account.deposit(100));
        assertEquals(1100, account.getBalance(), DELTA);
    }
}
