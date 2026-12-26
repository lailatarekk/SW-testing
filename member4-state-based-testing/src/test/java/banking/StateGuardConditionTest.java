package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Verified allows every operation, but the amount and the receiver must still be valid.
 * The state must stay Verified, whether the operation is accepted or refused.
 */
@DisplayName("Guard conditions inside Verified")
@ExtendWith(ResultLogger.class)
class StateGuardConditionTest {

    private static final double LIMIT = 1000;

    @ParameterizedTest(name = "{0}: {1}({2}) with balance {3} -> {4}, balance {5}")
    @CsvSource({
            "SG01, deposit,  0,       1000, false, 1000",
            "SG02, deposit,  -50,     1000, false, 1000",
            "SG03, deposit,  0.01,    1000, true,  1000.01",
            "SG04, withdraw, 0,       1000, false, 1000",
            "SG05, withdraw, -50,     1000, false, 1000",
            "SG06, withdraw, 1000,    1000, true,  0",
            "SG07, withdraw, 1000.01, 1000, false, 1000",
            "SG08, transfer, 0,       1000, false, 1000",
            "SG09, transfer, 1000,    5000, true,  4000",
            "SG10, transfer, 1000.01, 5000, false, 5000",
            "SG11, transfer, 600,     500,  false, 500"
    })
    void amountGuard(String id, String operation, double amount, double start, boolean expected, double balance) {
        Account account = new Account("ACC-1001", start, "Verified");
        Account receiver = new Account("ACC-2002", 0, "Verified");

        boolean result;
        if (operation.equals("deposit")) {
            result = account.deposit(amount);
        } else if (operation.equals("withdraw")) {
            result = account.withdraw(amount);
        } else {
            result = account.transfer(receiver, amount, LIMIT);
        }

        assertEquals(expected, result, id);
        assertEquals(balance, account.getBalance(), 0.001, id);
        assertEquals("Verified", account.getStatus(), id + ": a guard must not change the state");
    }

    @Test
    @DisplayName("SG12: transfer without a receiver is refused")
    void noReceiver() {
        Account account = new Account("ACC-1001", 1000, "Verified");

        assertFalse(account.transfer(null, 100, LIMIT));
        assertEquals(1000, account.getBalance(), 0.001);
        assertEquals("Verified", account.getStatus());
    }
}
