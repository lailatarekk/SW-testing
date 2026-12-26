package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Every cell of the state transition matrix: 4 states x 4 events = 16 tests.
 * 6 transitions are legal and 10 are illegal. An illegal event must leave the state unchanged.
 */
@DisplayName("State transition matrix (4 states x 4 events)")
@ExtendWith(ResultLogger.class)
class StateTransitionMatrixTest {

    @ParameterizedTest(name = "{0}: {1} --{2}--> {3} ({4})")
    @CsvSource({
            // id,  start,      event,       expected,   kind
            "ST01, Unverified, Verify,      Verified,   legal",
            "ST02, Unverified, Violation,   Unverified, illegal",
            "ST03, Unverified, Appeal,      Unverified, illegal",
            "ST04, Unverified, AdminAction, Closed,     legal",
            "ST05, Verified,   Verify,      Verified,   illegal",
            "ST06, Verified,   Violation,   Suspended,  legal",
            "ST07, Verified,   Appeal,      Verified,   illegal",
            "ST08, Verified,   AdminAction, Closed,     legal",
            "ST09, Suspended,  Verify,      Suspended,  illegal",
            "ST10, Suspended,  Violation,   Suspended,  illegal",
            "ST11, Suspended,  Appeal,      Verified,   legal",
            "ST12, Suspended,  AdminAction, Closed,     legal",
            "ST13, Closed,     Verify,      Closed,     illegal",
            "ST14, Closed,     Violation,   Closed,     illegal",
            "ST15, Closed,     Appeal,      Closed,     illegal",
            "ST16, Closed,     AdminAction, Closed,     illegal"
    })
    void transition(String id, String start, String event, String expected, String kind) {
        Account account = new Account("ACC-1001", 1000, start);

        account.updateStatus(event);

        assertEquals(expected, account.getStatus(), id + ": wrong state");
        assertEquals(1000, account.getBalance(), 0.001, id + ": an event must not change the balance");
    }
}
