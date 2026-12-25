package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DEFECT-REVEALING tests. Each asserts what the SPECIFICATION (guidelines docx / project PDF)
 * requires, and FAILS against the TA's BankingSystemCodePackage.java - that is the point.
 * Excluded from the normal build (tag "defect"). Run with:  mvn test -Pdefects
 */
@Tag("defect")
@DisplayName("Defects found (expected to FAIL against the provided code)")
class SpecDefectTest {

    private static final double D = 0.0001;

    @Test
    @DisplayName("DEF-01: transfer error must read '($1,000.00)' (guidelines section 4) - code prints '($1000.0)'")
    void transferMessageFormat() {
        AccountService s = new AccountService();
        s.addAccount(new Account("ACC-1001", 5000, "Verified"));
        s.addAccount(new Account("ACC-2002", 0, "Verified"));
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                new ClientController(s).handleTransfer("ACC-1001", "ACC-2002", 1500));
    }

    @Test
    @DisplayName("DEF-02: limit is $1,000 per DAY - second 600 transfer the same day must fail")
    void dailyLimitNotEnforced() {
        AccountService s = new AccountService();
        Account a = new Account("ACC-1001", 5000, "Verified");
        s.addAccount(a);
        s.addAccount(new Account("ACC-2002", 0, "Verified"));
        ClientController c = new ClientController(s);
        assertEquals("Transfer successful", c.handleTransfer("ACC-1001", "ACC-2002", 600));
        assertNotEquals("Transfer successful", c.handleTransfer("ACC-1001", "ACC-2002", 600),
                "1,200 sent in one day");
    }

    @Test
    @DisplayName("DEF-03: deposit on Unverified must fail (spec: no deposits in Unverified)")
    void depositUnverified() {
        assertFalse(new Account("ACC-1001", 0, "Unverified").deposit(100));
    }

    @Test
    @DisplayName("DEF-04: withdraw on Unverified must fail (spec: no withdrawals in Unverified)")
    void withdrawUnverified() {
        assertFalse(new Account("ACC-1001", 100, "Unverified").withdraw(10));
    }

    @Test
    @DisplayName("DEF-05: transfer FROM Unverified must fail")
    void transferFromUnverified() {
        assertFalse(new Account("ACC-1001", 100, "Unverified")
                .transfer(new Account("ACC-2002", 0, "Verified"), 10, 1000));
    }

    @Test
    @DisplayName("DEF-06: Suspended = withdrawals/transfers locked - validateTransactionMetrics must reject any amount")
    void suspendedSmallAmount() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(50, 1000, "Suspended", 700));
    }

    @Test
    @DisplayName("DEF-07: creditScore 299 must throw IllegalArgumentException")
    void scoreTooLow() {
        assertThrows(IllegalArgumentException.class,
                () -> TransactionProcessor.validateTransactionMetrics(50, 1000, "Verified", 299));
    }

    @Test
    @DisplayName("DEF-08: creditScore 851 must throw IllegalArgumentException")
    void scoreTooHigh() {
        assertThrows(IllegalArgumentException.class,
                () -> TransactionProcessor.validateTransactionMetrics(50, 1000, "Verified", 851));
    }

    @Test
    @DisplayName("DEF-09: validateTransactionMetrics ignores 'balance' - amount 900 > balance 100 must be rejected")
    void balanceIgnored() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(900, 100, "Verified", 700));
    }

    @Test
    @DisplayName("DEF-10: deposit(NaN) must be rejected (balance becomes NaN)")
    void depositNaN() {
        Account a = new Account("ACC-1001", 100, "Verified");
        assertFalse(a.deposit(Double.NaN));
        assertEquals(100, a.getBalance(), D);
    }
}
