package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Longer paths through the state diagram. Every scenario starts with a new Unverified account.
 */
@DisplayName("Scenarios from the state diagram")
@ExtendWith(ResultLogger.class)
class StateScenarioTest {

    private static final double LIMIT = 1000;

    private Account account;
    private Account other;

    @BeforeEach
    void newAccounts() {
        account = new Account("ACC-1001", 1000, "Unverified");
        other = new Account("ACC-2002", 0, "Verified");
    }

    @Test
    @DisplayName("SC01: Verify unlocks deposit, withdraw and transfer")
    void verifyUnlocksOperations() {
        account.updateStatus("Verify");

        assertTrue(account.deposit(200));
        assertTrue(account.withdraw(300));
        assertTrue(account.transfer(other, 100, LIMIT));
        assertEquals(800, account.getBalance(), 0.001);
        assertEquals(100, other.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC02: a rejected account is Closed and cannot be verified later")
    void rejectedAccountStaysClosed() {
        account.updateStatus("AdminAction");
        account.updateStatus("Verify");

        assertEquals("Closed", account.getStatus());
        assertFalse(account.deposit(100));
    }

    @Test
    @DisplayName("SC03: a Suspended account tries a transaction -> withdraw and transfer refused")
    void suspendedAccountTriesTransaction() {
        account.updateStatus("Verify");
        account.updateStatus("Violation");

        assertEquals("Suspended", account.getStatus());
        assertFalse(account.withdraw(50));
        assertFalse(account.transfer(other, 50, LIMIT));
        assertEquals(1000, account.getBalance(), 0.001);
        assertEquals(0, other.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC04: Appeal returns to Verified and withdraw works again")
    void appealRestoresVerified() {
        account.updateStatus("Verify");
        account.updateStatus("Violation");
        assertFalse(account.withdraw(100));

        account.updateStatus("Appeal");

        assertEquals("Verified", account.getStatus());
        assertTrue(account.withdraw(100));
        assertEquals(900, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC05: a Verified account is closed -> deposit and withdraw refused")
    void closedFromVerified() {
        account.updateStatus("Verify");
        account.updateStatus("AdminAction");

        assertEquals("Closed", account.getStatus());
        assertFalse(account.deposit(100));
        assertFalse(account.withdraw(100));
        assertEquals(1000, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC06: a Suspended account is closed -> deposit is refused too")
    void closedFromSuspended() {
        account.updateStatus("Verify");
        account.updateStatus("Violation");
        assertTrue(account.deposit(100));

        account.updateStatus("AdminAction");

        assertEquals("Closed", account.getStatus());
        assertFalse(account.deposit(100));
        assertEquals(1100, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC07: Closed is final -> all four events are ignored")
    void closedIsFinal() {
        account.updateStatus("AdminAction");

        for (String event : new String[]{"Verify", "Violation", "Appeal", "AdminAction"}) {
            account.updateStatus(event);
            assertEquals("Closed", account.getStatus(), "Closed must ignore " + event);
        }
    }

    @Test
    @DisplayName("SC08: full life of an account: Verify, Violation, Appeal, AdminAction")
    void fullLife() {
        String[] events = {"Verify", "Violation", "Appeal", "AdminAction"};
        String[] expected = {"Verified", "Suspended", "Verified", "Closed"};

        for (int i = 0; i < events.length; i++) {
            account.updateStatus(events[i]);
            assertEquals(expected[i], account.getStatus(), "after " + events[i]);
        }
    }

    @Test
    @DisplayName("SC09: suspended and restored three times, the balance stays correct")
    void repeatedSuspensions() {
        account.updateStatus("Verify");
        for (int i = 0; i < 3; i++) {
            account.updateStatus("Violation");
            assertFalse(account.withdraw(100));
            account.updateStatus("Appeal");
            assertTrue(account.withdraw(100));
        }
        assertEquals("Verified", account.getStatus());
        assertEquals(700, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC10: illegal events in the middle of a path change nothing")
    void illegalEventsInThePath() {
        account.updateStatus("Verify");
        account.updateStatus("Violation");

        account.updateStatus("Verify");
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());

        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());
    }

    @Test
    @DisplayName("SC11: an event that is not in the diagram changes nothing")
    void unknownEvent() {
        account.updateStatus("Verify");
        account.updateStatus("Delete");

        assertEquals("Verified", account.getStatus());
    }

    @Test
    @DisplayName("SC12: a transfer is refused after the receiver is closed")
    void receiverIsClosed() {
        account.updateStatus("Verify");
        assertTrue(account.transfer(other, 100, LIMIT));

        other.updateStatus("AdminAction");

        assertFalse(account.transfer(other, 100, LIMIT));
        assertEquals(900, account.getBalance(), 0.001);
        assertEquals(100, other.getBalance(), 0.001);
    }
}
