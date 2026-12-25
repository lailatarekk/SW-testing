package com.bank.statebased;

import com.bank.provided.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * State-based tests run against the ORIGINAL handout Account class.
 * Each test reproduces a behaviour that contradicts the state diagram/table.
 * The assertions describe what the original code actually does, so these
 * tests PASS when the defect is present (they document the defect).
 */
@DisplayName("Provided Account: state defects reproduced")
@ExtendWith(ResultLogger.class)
class ProvidedAccountStateDefectTest {

    @Test
    @DisplayName("D01: Closed account is re-opened by setStatus(\"Verified\") - illegal transition accepted")
    void closedCanBeReopened() {
        Account acc = new Account(1000, "Closed");
        assertFalse(acc.withdraw(100));             // correct: Closed blocks withdraw

        acc.setStatus("Verified");                    // diagram: Closed has no exits

        assertTrue(acc.withdraw(100));               // DEFECT: account works again
        assertEquals(900, acc.getBalance(), 0.001);
    }

    @Test
    @DisplayName("D02: Unverified account can deposit and withdraw - no Unverified state check")
    void unverifiedCanTransact() {
        Account acc = new Account(1000, "Unverified");

        assertTrue(acc.deposit(100));                // DEFECT: should be view only
        assertTrue(acc.withdraw(100));               // DEFECT
        assertEquals(1000, acc.getBalance(), 0.001);
    }

    @Test
    @DisplayName("D03: status \"closed\" (lower case) bypasses the Closed check")
    void caseSensitiveStatus() {
        Account acc = new Account(1000, "closed");

        assertTrue(acc.deposit(100));                // DEFECT: equals("Closed") is case-sensitive
        assertTrue(acc.withdraw(100));
    }

    @Test
    @DisplayName("D04: Suspended account can deposit although the state table says 'View only'")
    void suspendedDeposit() {
        Account acc = new Account(1000, "Suspended");

        assertTrue(acc.deposit(100));                // spec conflict (see report, finding F2)
        assertFalse(acc.withdraw(100));              // correct: withdraw blocked
        assertEquals(1100, acc.getBalance(), 0.001);
    }

    @Test
    @DisplayName("D05: negative withdrawal in Verified increases the balance")
    void negativeWithdraw() {
        Account acc = new Account(1000, "Verified");

        assertTrue(acc.withdraw(-500));              // DEFECT: no amount <= 0 guard
        assertEquals(1500, acc.getBalance(), 0.001);
    }

    @Test
    @DisplayName("D06: any unknown status string (e.g. \"Frozen\") is accepted and behaves like Verified")
    void unknownStatusAccepted() {
        Account acc = new Account(1000, "Verified");
        acc.setStatus("Frozen");

        assertTrue(acc.withdraw(100));               // DEFECT: no validation of states
        assertEquals(900, acc.getBalance(), 0.001);
    }
}
