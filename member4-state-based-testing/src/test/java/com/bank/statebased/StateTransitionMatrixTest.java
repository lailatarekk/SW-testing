package com.bank.statebased;

import com.bank.model.Account;
import com.bank.model.AccountEvent;
import com.bank.model.AccountState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Executes every cell of the state transition matrix:
 * 4 states x 4 events = 16 test cases (6 legal transitions + 10 illegal ones / sneak paths).
 */
@DisplayName("State transition matrix (4 states x 4 events)")
@ExtendWith(ResultLogger.class)
class StateTransitionMatrixTest {

    @ParameterizedTest(name = "{0}: {1} --{2}--> expected {3} (legal={4})")
    @CsvSource({
            // id,  start state, event,        expected state, legal?
            "ST01, UNVERIFIED, VERIFY,       VERIFIED,   true",
            "ST02, UNVERIFIED, VIOLATION,    UNVERIFIED, false",
            "ST03, UNVERIFIED, APPEAL,       UNVERIFIED, false",
            "ST04, UNVERIFIED, ADMIN_ACTION, CLOSED,     true",
            "ST05, VERIFIED,   VERIFY,       VERIFIED,   false",
            "ST06, VERIFIED,   VIOLATION,    SUSPENDED,  true",
            "ST07, VERIFIED,   APPEAL,       VERIFIED,   false",
            "ST08, VERIFIED,   ADMIN_ACTION, CLOSED,     true",
            "ST09, SUSPENDED,  VERIFY,       SUSPENDED,  false",
            "ST10, SUSPENDED,  VIOLATION,    SUSPENDED,  false",
            "ST11, SUSPENDED,  APPEAL,       VERIFIED,   true",
            "ST12, SUSPENDED,  ADMIN_ACTION, CLOSED,     true",
            "ST13, CLOSED,     VERIFY,       CLOSED,     false",
            "ST14, CLOSED,     VIOLATION,    CLOSED,     false",
            "ST15, CLOSED,     APPEAL,       CLOSED,     false",
            "ST16, CLOSED,     ADMIN_ACTION, CLOSED,     false"
    })
    void transitionMatrixCell(String id, AccountState start, AccountEvent event,
                              AccountState expected, boolean legal) {
        Account account = new Account("123456789", "John Doe", 1000.0, start);

        boolean accepted = account.handle(event);

        assertEquals(legal, accepted, id + ": wrong legal/illegal decision");
        assertEquals(expected, account.getState(), id + ": wrong resulting state");
        assertEquals(1000.0, account.getBalance(), 0.001, id + ": a transition must never change the balance");
    }
}
