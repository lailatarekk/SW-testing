package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Each test expects what the state diagram requires, and FAILS because the given code breaks it.
 * These tests are not part of the normal run. Run them with: mvn test -Pdefects
 */
@Tag("defect")
@DisplayName("State defects of the given code (expected to fail)")
@ExtendWith(ResultLogger.class)
class StateDefectTest {

    private static final double LIMIT = 1000;

    @Test
    @DisplayName("SD01: an Unverified account must not deposit")
    void unverifiedDeposit() {
        assertFalse(new Account("ACC-1001", 1000, "Unverified").deposit(100));
    }

    @Test
    @DisplayName("SD02: an Unverified account must not withdraw")
    void unverifiedWithdraw() {
        assertFalse(new Account("ACC-1001", 1000, "Unverified").withdraw(100));
    }

    @Test
    @DisplayName("SD03: an Unverified account must not send a transfer")
    void unverifiedSender() {
        Account receiver = new Account("ACC-2002", 500, "Verified");
        assertFalse(new Account("ACC-1001", 1000, "Unverified").transfer(receiver, 100, LIMIT));
    }

    @Test
    @DisplayName("SD04: an Unverified account must not receive a transfer")
    void unverifiedReceiver() {
        Account receiver = new Account("ACC-2002", 500, "Unverified");
        assertFalse(new Account("ACC-1001", 1000, "Verified").transfer(receiver, 100, LIMIT));
    }

    @Test
    @DisplayName("SD05: a Closed account must not be opened again")
    void closedIsReopened() {
        Account account = new Account("ACC-1001", 1000, "Closed");
        account.setStatus("Verified");
        assertEquals("Closed", account.getStatus());
    }

    @Test
    @DisplayName("SD06: a status that is not in the diagram must not be accepted")
    void unknownStatus() {
        Account account = new Account("ACC-1001", 1000, "Verified");
        account.setStatus("Frozen");
        assertEquals("Verified", account.getStatus());
    }

    @Test
    @DisplayName("SD07: a status written as \"closed\" must not allow a deposit")
    void lowerCaseClosed() {
        assertFalse(new Account("ACC-1001", 1000, "closed").deposit(100));
    }
}
