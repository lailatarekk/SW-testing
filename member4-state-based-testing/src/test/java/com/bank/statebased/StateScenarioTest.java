package com.bank.statebased;

import com.bank.model.Account;
import com.bank.model.AccountEvent;
import com.bank.model.AccountState;
import com.bank.model.AccountStateMachine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Scenario (path) tests generated from the state diagram. Each test walks a
 * sequence of events and checks state, allowed operations and balance at every step.
 */
@DisplayName("State diagram scenarios")
@ExtendWith(ResultLogger.class)
class StateScenarioTest {

    private Account account;

    @BeforeEach
    void newClient() {
        account = new Account("123456789", "John Doe", 1000.0);
    }

    @Test
    @DisplayName("SC01: a new client starts in Unverified and cannot transact")
    void newClientStartsUnverified() {
        assertEquals(AccountState.UNVERIFIED, account.getState());
        assertFalse(account.deposit(100));
        assertFalse(account.withdraw(100));
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC02: Verify unlocks deposit and withdraw (Unverified -> Verified)")
    void verifyUnlocksTransactions() {
        assertTrue(account.verify());
        assertEquals(AccountState.VERIFIED, account.getState());
        assertTrue(account.deposit(200));
        assertEquals(1200.0, account.getBalance(), 0.001);
        assertTrue(account.withdraw(300));
        assertEquals(900.0, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC03: a Suspended account tries a transaction -> withdraw/transfer rejected, balance kept")
    void suspendedAccountTriesTransaction() {
        account.verify();
        assertTrue(account.violation());
        Account other = new Account("987654321", "Jane Roe", 0.0, AccountState.VERIFIED);

        assertEquals(AccountState.SUSPENDED, account.getState());
        assertFalse(account.withdraw(50));
        assertFalse(account.transfer(other, 50));
        assertEquals(1000.0, account.getBalance(), 0.001);
        assertEquals(0.0, other.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC04: Appeal from Suspended returns to Verified and withdraw works again")
    void appealRestoresVerified() {
        account.verify();
        account.violation();
        assertFalse(account.withdraw(100));

        assertTrue(account.appeal());

        assertEquals(AccountState.VERIFIED, account.getState());
        assertTrue(account.withdraw(100));
        assertEquals(900.0, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC05: Deposit in Closed -> fail (Verified -AdminAction-> Closed)")
    void depositInClosedFails() {
        account.verify();
        assertTrue(account.adminClose());

        assertEquals(AccountState.CLOSED, account.getState());
        assertFalse(account.deposit(100));
        assertFalse(account.withdraw(100));
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC06: Suspended -AdminAction-> Closed, then no transaction is possible")
    void suspendedToClosed() {
        account.verify();
        account.violation();

        assertTrue(account.adminClose());

        assertEquals(AccountState.CLOSED, account.getState());
        assertFalse(account.deposit(10));
        assertTrue(account.canPerform(com.bank.model.Action.VIEW_STATEMENT));
    }

    @Test
    @DisplayName("SC07: Closed is a final state - every event is rejected (sneak paths)")
    void closedIsFinal() {
        account.verify();
        account.adminClose();

        for (AccountEvent e : AccountEvent.values()) {
            assertFalse(account.handle(e), "Closed must reject " + e);
            assertEquals(AccountState.CLOSED, account.getState());
        }
        assertTrue(AccountStateMachine.legalEvents(AccountState.CLOSED).isEmpty());
        assertTrue(account.getState().isFinal());
    }

    @Test
    @DisplayName("SC08: full lifecycle path Unverified->Verified->Suspended->Verified->Closed")
    void fullLifecyclePath() {
        assertFalse(AccountState.VERIFIED.isFinal());
        AccountEvent[] path = {AccountEvent.VERIFY, AccountEvent.VIOLATION,
                AccountEvent.APPEAL, AccountEvent.ADMIN_ACTION};
        AccountState[] expected = {AccountState.VERIFIED, AccountState.SUSPENDED,
                AccountState.VERIFIED, AccountState.CLOSED};

        for (int i = 0; i < path.length; i++) {
            assertTrue(account.handle(path[i]), "step " + (i + 1));
            assertEquals(expected[i], account.getState(), "step " + (i + 1));
        }
    }

    @Test
    @DisplayName("SC09: repeated Violation/Appeal cycles keep the balance consistent")
    void repeatedSuspendAppealCycles() {
        account.verify();
        for (int i = 0; i < 3; i++) {
            assertTrue(account.violation());
            assertFalse(account.withdraw(100));
            assertTrue(account.appeal());
            assertTrue(account.withdraw(100));
        }
        assertEquals(700.0, account.getBalance(), 0.001);
        assertEquals(AccountState.VERIFIED, account.getState());
    }

    @Test
    @DisplayName("SC10: an illegal event in the middle of a path leaves the state unchanged")
    void illegalEventMidPath() {
        account.verify();
        account.violation();

        assertFalse(account.verify());      // Verify is not legal from Suspended
        assertFalse(account.violation());   // already suspended

        assertEquals(AccountState.SUSPENDED, account.getState());
        assertTrue(account.appeal());       // the legal path still works afterwards
    }

    @Test
    @DisplayName("SC11: transfer to a Closed target is rejected and both balances stay the same")
    void transferToClosedTarget() {
        account.verify();
        Account closed = new Account("555000111", "Old Client", 50.0, AccountState.CLOSED);

        assertFalse(account.transfer(closed, 100));

        assertEquals(1000.0, account.getBalance(), 0.001);
        assertEquals(50.0, closed.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC12: every applied transition is recorded in the statement (View Statement)")
    void transitionsAreRecorded() {
        account.verify();
        account.deposit(100);
        account.violation();
        account.appeal();   // 3 transitions + 1 deposit

        List<String> statement = account.viewStatement();

        assertEquals(4, statement.size());
        assertEquals("STATE Unverified -Verify-> Verified", statement.get(0));
        assertTrue(statement.get(1).startsWith("DEPOSIT"));
        assertEquals("STATE Verified -Violation-> Suspended", statement.get(2));
        assertEquals("STATE Suspended -Appeal-> Verified", statement.get(3));
    }
}
