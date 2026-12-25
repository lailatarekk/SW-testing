package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SECTION A - BLACK-BOX tests through the controller (what the GUI sees):
 * GUI -> ClientController -> AccountService -> Account.
 */
@DisplayName("Section A - Black-box: ClientController + AccountService")
class ServiceAndControllerBlackBoxTest {

    private static final double D = 0.0001;
    private AccountService service;
    private ClientController controller;
    private Account verified, suspended, closed;

    @BeforeEach
    void setUp() {
        service = new AccountService();
        verified  = new Account("ACC-1001", 1000, "Verified");
        suspended = new Account("ACC-2002", 1000, "Suspended");
        closed    = new Account("ACC-3003", 1000, "Closed");
        service.addAccount(verified);
        service.addAccount(suspended);
        service.addAccount(closed);
        controller = new ClientController(service);
    }

    @ParameterizedTest(name = "{0}: deposit {2} into {1} -> \"{3}\"")
    @CsvSource(value = {
        "BB-C01 | ACC-1001 | 200  | Deposit successful",
        "BB-C02 | ACC-1001 | -5   | Deposit failed: Invalid amount or account closed",
        "BB-C03 | ACC-3003 | 200  | Deposit failed: Invalid amount or account closed",
        "BB-C04 | ACC-9999 | 200  | Deposit failed: Invalid amount or account closed",  // unknown account
    }, delimiter = '|')
    void depositMessages(String id, String accNo, double amount, String expected) {
        assertEquals(expected, controller.handleDeposit(accNo, amount), id);
    }

    @ParameterizedTest(name = "{0}: withdraw {2} from {1} -> success={3}")
    @CsvSource(value = {
        "BB-C05 | ACC-1001 | 200  | true",
        "BB-C06 | ACC-1001 | 1001 | false",   // overdraft
        "BB-C07 | ACC-2002 | 10   | false",   // suspended
        "BB-C08 | ACC-9999 | 10   | false",   // unknown account
    }, delimiter = '|')
    void withdrawMessages(String id, String accNo, double amount, boolean ok) {
        String expected = ok ? "Withdrawal successful"
            : "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";
        assertEquals(expected, controller.handleWithdrawal(accNo, amount), id);
    }

    @Test
    @DisplayName("BB-C09: transfer 300 between Verified accounts -> success, both balances updated")
    void transferOk() {
        Account target = new Account("ACC-4004", 0, "Verified");
        service.addAccount(target);
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-4004", 300));
        assertEquals(700, verified.getBalance(), D);
        assertEquals(300, target.getBalance(), D);
    }

    @ParameterizedTest(name = "{0}: transfer {1} -> {2}, amount {3} -> fails")
    @CsvSource(value = {
        "BB-C10 | ACC-1001 | ACC-3003 | 100",      // receiver closed
        "BB-C11 | ACC-2002 | ACC-1001 | 100",      // sender suspended
        "BB-C12 | ACC-1001 | ACC-2002 | 1000.01",  // above limit
    }, delimiter = '|')
    void transferFails(String id, String src, String dst, double amount) {
        assertTrue(controller.handleTransfer(src, dst, amount).startsWith("Transfer failed: Check status"), id);
    }

    @ParameterizedTest(name = "{0}: transfer {1} -> {2} -> Account not found")
    @CsvSource(value = {
        "BB-C13 | ACC-9999 | ACC-1001",
        "BB-C14 | ACC-1001 | ACC-9999",
    }, delimiter = '|')
    void transferUnknown(String id, String src, String dst) {
        assertEquals("Transfer failed: Account not found", controller.handleTransfer(src, dst, 10), id);
    }
}
