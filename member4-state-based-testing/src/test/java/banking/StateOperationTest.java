package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What each state allows. Every operation uses an amount of 100.
 * The four Unverified cells are in StateDefectTest, because the given code gets them wrong.
 */
@DisplayName("Operations in each state")
@ExtendWith(ResultLogger.class)
class StateOperationTest {

    private static final double LIMIT = 1000;

    @ParameterizedTest(name = "{0}: deposit in {1} -> {2}, balance {3}")
    @CsvSource({
            "SA01, Verified,  true,  1100",
            "SA02, Suspended, true,  1100",
            "SA03, Closed,    false, 1000"
    })
    void deposit(String id, String state, boolean expected, double balance) {
        Account account = new Account("ACC-1001", 1000, state);

        assertEquals(expected, account.deposit(100), id);
        assertEquals(balance, account.getBalance(), 0.001, id);
        assertEquals(state, account.getStatus(), id + ": an operation must not change the state");
    }

    @ParameterizedTest(name = "{0}: withdraw in {1} -> {2}, balance {3}")
    @CsvSource({
            "SA04, Verified,  true,  900",
            "SA05, Suspended, false, 1000",
            "SA06, Closed,    false, 1000"
    })
    void withdraw(String id, String state, boolean expected, double balance) {
        Account account = new Account("ACC-1001", 1000, state);

        assertEquals(expected, account.withdraw(100), id);
        assertEquals(balance, account.getBalance(), 0.001, id);
        assertEquals(state, account.getStatus(), id + ": an operation must not change the state");
    }

    @ParameterizedTest(name = "{0}: transfer from {1} to {2} -> {3}, balances {4} / {5}")
    @CsvSource({
            "SA07, Verified,  Verified,  true,  900,  600",
            "SA08, Suspended, Verified,  false, 1000, 500",
            "SA09, Closed,    Verified,  false, 1000, 500",
            "SA10, Verified,  Suspended, true,  900,  600",
            "SA11, Verified,  Closed,    false, 1000, 500"
    })
    void transfer(String id, String from, String to, boolean expected, double senderBalance, double receiverBalance) {
        Account sender = new Account("ACC-1001", 1000, from);
        Account receiver = new Account("ACC-2002", 500, to);

        assertEquals(expected, sender.transfer(receiver, 100, LIMIT), id);
        assertEquals(senderBalance, sender.getBalance(), 0.001, id + ": sender");
        assertEquals(receiverBalance, receiver.getBalance(), 0.001, id + ": receiver");
    }
}
