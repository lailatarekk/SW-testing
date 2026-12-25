package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SECTION B - WHITE-BOX tests for AccountService (the only LOOP in the code: findAccount)
 * and the decision branches of ClientController.
 * Loop-coverage rule: run the loop 0 times, 1 time, many times, and exit both ways
 * (found inside the loop / fell through to 'return null').
 */
@DisplayName("Section B - White-box: AccountService + ClientController")
class AccountServiceWhiteBoxTest {

    @Test @DisplayName("WB-F0 | loop x0 (empty list) -> return null")
    void loopZero() { assertNull(new AccountService().findAccount("ACC-1001")); }

    @Test @DisplayName("WB-F1 | loop x1, if=T -> found on first")
    void loopOneFound() {
        AccountService s = new AccountService();
        Account a = new Account("ACC-1001", 0, "Verified");
        s.addAccount(a);
        assertSame(a, s.findAccount("ACC-1001"));
    }

    @Test @DisplayName("WB-F2 | loop x1, if=F -> return null")
    void loopOneMiss() {
        AccountService s = new AccountService();
        s.addAccount(new Account("ACC-1001", 0, "Verified"));
        assertNull(s.findAccount("ACC-2002"));
    }

    @Test @DisplayName("WB-F3 | loop x many (3), found on the last")
    void loopManyFound() {
        AccountService s = new AccountService();
        s.addAccount(new Account("ACC-1001", 0, "Verified"));
        s.addAccount(new Account("ACC-2002", 0, "Verified"));
        Account c = new Account("ACC-3003", 0, "Verified");
        s.addAccount(c);
        assertSame(c, s.findAccount("ACC-3003"));
    }

    @Test @DisplayName("WB-F4 | loop x many, not found -> null")
    void loopManyMiss() {
        AccountService s = new AccountService();
        s.addAccount(new Account("ACC-1001", 0, "Verified"));
        s.addAccount(new Account("ACC-2002", 0, "Verified"));
        assertNull(s.findAccount("ACC-9999"));
    }

    @Test @DisplayName("WB-S1 | processDeposit: acc==null branch and found branch")
    void processDeposit() {
        AccountService s = new AccountService();
        s.addAccount(new Account("ACC-1001", 0, "Verified"));
        assertFalse(s.processDeposit("ACC-9999", 10));
        assertTrue(s.processDeposit("ACC-1001", 10));
    }

    @Test @DisplayName("WB-S2 | processWithdrawal: acc==null branch and found branch")
    void processWithdrawal() {
        AccountService s = new AccountService();
        s.addAccount(new Account("ACC-1001", 50, "Verified"));
        assertFalse(s.processWithdrawal("ACC-9999", 10));
        assertTrue(s.processWithdrawal("ACC-1001", 10));
    }

    @Test @DisplayName("WB-C1 | handleTransfer: source==null (short-circuit) / target==null / both found")
    void controllerBranches() {
        AccountService s = new AccountService();
        s.addAccount(new Account("ACC-1001", 500, "Verified"));
        s.addAccount(new Account("ACC-2002", 0, "Verified"));
        ClientController c = new ClientController(s);
        assertEquals("Transfer failed: Account not found", c.handleTransfer("X", "ACC-2002", 10));
        assertEquals("Transfer failed: Account not found", c.handleTransfer("ACC-1001", "X", 10));
        assertEquals("Transfer successful", c.handleTransfer("ACC-1001", "ACC-2002", 10));
        assertTrue(c.handleTransfer("ACC-1001", "ACC-2002", 9999).startsWith("Transfer failed: Check"));
        assertEquals("Withdrawal successful", c.handleWithdrawal("ACC-1001", 1));
        assertEquals("Deposit successful", c.handleDeposit("ACC-1001", 1));
    }
}
