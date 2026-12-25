package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SECTION B - WHITE-BOX tests for Account, derived from the Control Flow Graphs.
 *
 * deposit():  D1 = Closed || amount<=0                                (2 conditions)
 * withdraw(): W1 = Closed || Suspended || amount<=0                   (3 conditions)
 *             W2 = amount > balance
 * transfer(): T1 = Closed || Suspended                                (2 conditions)
 *             T2 = amount<=0 || amount>limit || amount>balance        (3 conditions)
 *             T3 = target==null || target Closed                      (2 conditions)
 * updateStatus(): switch with 4 cases + default, 3 inner ifs
 *
 * Each test name = test ID | path | decision/condition outcomes covered.
 * Together: 100% statement, 100% branch, every atomic condition true and false.
 */
@DisplayName("Section B - White-box: Account")
class AccountWhiteBoxTest {

    private static final double D = 0.0001;
    private static Account acc(double b, String s) { return new Account("ACC-1001", b, s); }

    // ---------------- deposit()  V(G) = 1 + 1 = 2, conditions = 2 + 1 = 3 ----------------
    @Test @DisplayName("WB-D1 | D1=T via Closed (short-circuit)")
    void d1() { Account a = acc(100, "Closed"); assertFalse(a.deposit(5)); assertEquals(100, a.getBalance(), D); }

    @Test @DisplayName("WB-D2 | D1=T via amount<=0")
    void d2() { Account a = acc(100, "Verified"); assertFalse(a.deposit(0)); assertEquals(100, a.getBalance(), D); }

    @Test @DisplayName("WB-D3 | D1=F -> balance += amount")
    void d3() { Account a = acc(100, "Verified"); assertTrue(a.deposit(5)); assertEquals(105, a.getBalance(), D); }

    // ---------------- withdraw()  V(G) = 2 + 1 = 3, conditions = 4 + 1 = 5 ----------------
    @Test @DisplayName("WB-W1 | W1=T via Closed")
    void w1() { Account a = acc(100, "Closed"); assertFalse(a.withdraw(5)); assertEquals(100, a.getBalance(), D); }

    @Test @DisplayName("WB-W2 | W1=T via Suspended (suspended account check)")
    void w2() { Account a = acc(100, "Suspended"); assertFalse(a.withdraw(5)); assertEquals(100, a.getBalance(), D); }

    @Test @DisplayName("WB-W3 | W1=T via amount<=0 (negative amount handling)")
    void w3() { Account a = acc(100, "Verified"); assertFalse(a.withdraw(-5)); assertEquals(100, a.getBalance(), D); }

    @Test @DisplayName("WB-W4 | W1=F, W2=T (overdraft condition)")
    void w4() { Account a = acc(100, "Verified"); assertFalse(a.withdraw(100.01)); assertEquals(100, a.getBalance(), D); }

    @Test @DisplayName("WB-W5 | W1=F, W2=F -> balance -= amount")
    void w5() { Account a = acc(100, "Verified"); assertTrue(a.withdraw(40)); assertEquals(60, a.getBalance(), D); }

    // ---------------- transfer()  V(G) = 3 + 1 = 4, conditions = 7 + 1 = 8 ----------------
    private final Account target = new Account("ACC-2002", 0, "Verified");

    @Test @DisplayName("WB-T1 | T1=T via Closed")
    void t1() { assertFalse(acc(500, "Closed").transfer(target, 10, 1000)); }

    @Test @DisplayName("WB-T2 | T1=T via Suspended")
    void t2() { assertFalse(acc(500, "Suspended").transfer(target, 10, 1000)); }

    @Test @DisplayName("WB-T3 | T1=F, T2=T via amount<=0")
    void t3() { assertFalse(acc(500, "Verified").transfer(target, -1, 1000)); }

    @Test @DisplayName("WB-T4 | T2=T via amount>limit")
    void t4() { assertFalse(acc(5000, "Verified").transfer(target, 1001, 1000)); }

    @Test @DisplayName("WB-T5 | T2=T via amount>balance")
    void t5() { assertFalse(acc(500, "Verified").transfer(target, 501, 1000)); }

    @Test @DisplayName("WB-T6 | T2=F, T3=T via target==null")
    void t6() { assertFalse(acc(500, "Verified").transfer(null, 10, 1000)); }

    @Test @DisplayName("WB-T7 | T3=T via target Closed")
    void t7() {
        Account a = acc(500, "Verified");
        assertFalse(a.transfer(new Account("ACC-3003", 0, "Closed"), 10, 1000));
        assertEquals(500, a.getBalance(), D);
    }

    @Test @DisplayName("WB-T8 | T1=F, T2=F, T3=F -> money moves")
    void t8() {
        Account a = acc(500, "Verified");
        assertTrue(a.transfer(target, 200, 1000));
        assertEquals(300, a.getBalance(), D);
        assertEquals(200, target.getBalance(), D);
    }

    // ---------------- updateStatus()  switch: 5 outgoing edges + 3 inner ifs ----------------
    @Test @DisplayName("WB-U1 | case Verify, if=T: Unverified -> Verified")
    void u1() { Account a = acc(0, "Unverified"); a.updateStatus("Verify"); assertEquals("Verified", a.getStatus()); }

    @Test @DisplayName("WB-U2 | case Verify, if=F: Verified stays Verified")
    void u2() { Account a = acc(0, "Verified"); a.updateStatus("Verify"); assertEquals("Verified", a.getStatus()); }

    @Test @DisplayName("WB-U3 | case Violation, if=T: Verified -> Suspended")
    void u3() { Account a = acc(0, "Verified"); a.updateStatus("Violation"); assertEquals("Suspended", a.getStatus()); }

    @Test @DisplayName("WB-U4 | case Violation, if=F: Closed stays Closed")
    void u4() { Account a = acc(0, "Closed"); a.updateStatus("Violation"); assertEquals("Closed", a.getStatus()); }

    @Test @DisplayName("WB-U5 | case AdminAction: Verified -> Closed")
    void u5() { Account a = acc(0, "Verified"); a.updateStatus("AdminAction"); assertEquals("Closed", a.getStatus()); }

    @Test @DisplayName("WB-U6 | case Appeal, if=T: Suspended -> Verified")
    void u6() { Account a = acc(0, "Suspended"); a.updateStatus("Appeal"); assertEquals("Verified", a.getStatus()); }

    @Test @DisplayName("WB-U7 | case Appeal, if=F: Closed cannot appeal")
    void u7() { Account a = acc(0, "Closed"); a.updateStatus("Appeal"); assertEquals("Closed", a.getStatus()); }

    @Test @DisplayName("WB-U8 | default: unknown trigger changes nothing")
    void u8() { Account a = acc(0, "Verified"); a.updateStatus("Hack"); assertEquals("Verified", a.getStatus()); }

    // ---------------- accessors ----------------
    @Test @DisplayName("WB-A1 | getters / setStatus")
    void accessors() {
        Account a = new Account("ACC-7777", 10, "Verified");
        assertEquals("ACC-7777", a.getAccountNumber());
        a.setStatus("Suspended");
        assertEquals("Suspended", a.getStatus());
        assertFalse(a.withdraw(1));
    }
}
