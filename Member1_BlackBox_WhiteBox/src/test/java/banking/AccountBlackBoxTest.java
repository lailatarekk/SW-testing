package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SECTION A - BLACK-BOX tests for Account.deposit / withdraw / transfer
 * (code under test: BankingSystemCodePackage.java, provided by the TA - unchanged).
 * Derived from the SPECIFICATION only:
 *   EP  = Equivalence Partitioning class  (TEST_CASES.md section 1)
 *   BVA = Boundary Value Analysis point    (TEST_CASES.md section 2)
 * Every test checks the return value AND the balance(s) afterwards.
 */
@DisplayName("Section A - Black-box: Account")
class AccountBlackBoxTest {

    private static final double D = 0.0001;
    private static final double LIMIT = 1000.0;

    private static Account acc(double balance, String status) {
        return new Account("ACC-1001", balance, status);
    }

    // =====================================================================
    @Nested
    @DisplayName("deposit() - EP")
    class DepositEP {
        @ParameterizedTest(name = "{0}: deposit({1}) on {2} -> {3}, balance {4}")
        @CsvSource({
            // id,    amount, status,     expected, balanceAfter   // class
            "BB-D01,  200,    Verified,   true,     1200",           // EP1 valid amount, Verified
            "BB-D02,  -100,   Verified,   false,    1000",           // EP2 negative (PDF BB01)
            "BB-D03,  0,      Verified,   false,    1000",           // EP3 zero
            "BB-D04,  200,    Closed,     false,    1000",           // EP4 Closed
            "BB-D05,  200,    Suspended,  true,     1200",           // EP5 Suspended can still receive (dashboard spec locks only withdraw/transfer)
        })
        void partitions(String id, double amount, String status, boolean expected, double after) {
            Account a = acc(1000, status);
            assertEquals(expected, a.deposit(amount), id);
            assertEquals(after, a.getBalance(), D, id + " balance");
        }
    }

    @Nested
    @DisplayName("deposit() - BVA around 0")
    class DepositBVA {
        @ParameterizedTest(name = "{0}: deposit({1}) -> {2}")
        @CsvSource({
            "BB-D06, -0.01,   false, 1000",
            "BB-D07,  0.00,   false, 1000",      // ON the boundary
            "BB-D08,  0.01,   true,  1000.01",
            "BB-D09,  1000000,true,  1001000",   // large value: spec sets no deposit maximum
        })
        void boundaries(String id, double amount, boolean expected, double after) {
            Account a = acc(1000, "Verified");
            assertEquals(expected, a.deposit(amount), id);
            assertEquals(after, a.getBalance(), D, id + " balance");
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("withdraw() - EP")
    class WithdrawEP {
        @ParameterizedTest(name = "{0}: withdraw({1}) on {2} (balance {3}) -> {4}")
        @CsvSource({
            // id,    amount, status,    start, expected, after
            "BB-W01,  50,     Verified,  1000,  true,     950",   // EP1 valid (PDF BB02)
            "BB-W02,  500,    Verified,  100,   false,    100",   // EP2 overdraft (PDF BB03)
            "BB-W03,  50,     Suspended, 1000,  false,    1000",  // EP3 Suspended
            "BB-W04,  50,     Closed,    1000,  false,    1000",  // EP4 Closed
            "BB-W05,  -50,    Verified,  1000,  false,    1000",  // EP5 negative amount
            "BB-W06,  0,      Verified,  1000,  false,    1000",  // EP6 zero amount
        })
        void partitions(String id, double amount, String status, double start, boolean expected, double after) {
            Account a = acc(start, status);
            assertEquals(expected, a.withdraw(amount), id);
            assertEquals(after, a.getBalance(), D, id + " balance");
        }
    }

    @Nested
    @DisplayName("withdraw() - BVA around 0 and around the balance")
    class WithdrawBVA {
        @ParameterizedTest(name = "{0}: balance 500, withdraw({1}) -> {2}")
        @CsvSource({
            "BB-W07, -0.01,  false, 500",
            "BB-W08,  0.01,  true,  499.99",   // smallest valid
            "BB-W09, 499.99, true,  0.01",     // just below balance
            "BB-W10, 500.00, true,  0",        // EXACTLY the balance -> allowed ('>' not '>=')
            "BB-W11, 500.01, false, 500",      // just above balance
        })
        void boundaries(String id, double amount, boolean expected, double after) {
            Account a = acc(500, "Verified");
            assertEquals(expected, a.withdraw(amount), id);
            assertEquals(after, a.getBalance(), D, id + " balance");
        }

        @Test
        @DisplayName("BB-W12: empty account - withdraw(0.01) is an overdraft")
        void emptyAccount() {
            Account a = acc(0, "Verified");
            assertFalse(a.withdraw(0.01));
            assertEquals(0, a.getBalance(), D);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("transfer() - BVA on amount (limit 1000, balance 5000)")
    class TransferAmountBVA {
        @ParameterizedTest(name = "{0}: transfer({1}) -> {2}")
        @CsvSource({
            "BB-T01, -0.01,   false",
            "BB-T02,  0.00,   false",   // ON lower boundary
            "BB-T03,  0.01,   true",
            "BB-T04,  500,    true",    // nominal
            "BB-T05,  999.99, true",
            "BB-T06,  1000.00,true",    // ON the limit: allowed ('> limit' is rejected)
            "BB-T07,  1000.01,false",
            "BB-T08,  5000,   false",   // far above limit (and = balance)
        })
        void amount(String id, double amount, boolean expected) {
            Account from = acc(5000, "Verified");
            Account to = new Account("ACC-2002", 0, "Verified");
            assertEquals(expected, from.transfer(to, amount, LIMIT), id);
            double moved = expected ? amount : 0;
            assertEquals(5000 - moved, from.getBalance(), D, id + " sender");
            assertEquals(moved, to.getBalance(), D, id + " receiver");
        }
    }

    @Nested
    @DisplayName("transfer() - BVA on balance (balance 300)")
    class TransferBalanceBVA {
        @ParameterizedTest(name = "{0}: balance 300, transfer({1}) -> {2}")
        @CsvSource({
            "BB-T09, 299.99, true",
            "BB-T10, 300.00, true",    // exactly the balance
            "BB-T11, 300.01, false",
        })
        void balance(String id, double amount, boolean expected) {
            Account from = acc(300, "Verified");
            Account to = new Account("ACC-2002", 0, "Verified");
            assertEquals(expected, from.transfer(to, amount, LIMIT), id);
        }
    }

    @Nested
    @DisplayName("transfer() - EP on account status")
    class TransferStatusEP {
        @ParameterizedTest(name = "{0}: sender {1}, receiver {2} -> {3}")
        @CsvSource({
            "BB-T12, Verified,  Verified,  true",   // valid
            "BB-T13, Suspended, Verified,  false",  // sender suspended (transfer locked)
            "BB-T14, Closed,    Verified,  false",  // sender closed
            "BB-T15, Verified,  Closed,    false",  // receiver closed
            "BB-T16, Verified,  Suspended, true",   // receiver suspended: deposit is allowed in Suspended
        })
        void status(String id, String fromStatus, String toStatus, boolean expected) {
            Account from = acc(1000, fromStatus);
            Account to = new Account("ACC-2002", 0, toStatus);
            assertEquals(expected, from.transfer(to, 100, LIMIT), id);
            assertEquals(expected ? 900 : 1000, from.getBalance(), D, id + " sender");
            assertEquals(expected ? 100 : 0, to.getBalance(), D, id + " receiver");
        }

        @Test
        @DisplayName("BB-T17: transfer to null target -> false, balance unchanged")
        void nullTarget() {
            Account from = acc(1000, "Verified");
            assertFalse(from.transfer(null, 100, LIMIT));
            assertEquals(1000, from.getBalance(), D);
        }
    }

    @Test
    @DisplayName("BB-S01: deposit -> withdraw -> transfer sequence keeps balances consistent")
    void sequence() {
        Account a = acc(100, "Verified");
        Account b = new Account("ACC-2002", 0, "Verified");
        assertTrue(a.deposit(50));            assertEquals(150, a.getBalance(), D);
        assertTrue(a.withdraw(30));           assertEquals(120, a.getBalance(), D);
        assertTrue(a.transfer(b, 120, LIMIT));assertEquals(0,   a.getBalance(), D);
        assertEquals(120, b.getBalance(), D);
        assertFalse(a.withdraw(1));           assertEquals(0,   a.getBalance(), D);
    }
}
