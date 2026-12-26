package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The state rules as the user sees them: ClientController -> AccountService -> Account.
 */
@DisplayName("Messages for each state (through ClientController)")
@ExtendWith(ResultLogger.class)
class StateMessageTest {

    private static final String DEPOSIT_FAILED = "Deposit failed: Invalid amount or account closed";
    private static final String WITHDRAWAL_FAILED =
            "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";
    // Only the start is checked: the end of this message is a known bug (DEF-01 in the black-box part).
    private static final String TRANSFER_FAILED = "Transfer failed: Check status, balance, or transfer limit";

    private Account account;
    private Account other;
    private ClientController controller;

    @BeforeEach
    void twoVerifiedAccounts() {
        account = new Account("ACC-1001", 1000, "Verified");
        other = new Account("ACC-2002", 500, "Verified");
        AccountService service = new AccountService();
        service.addAccount(account);
        service.addAccount(other);
        controller = new ClientController(service);
    }

    @Test
    @DisplayName("SM01: deposit into a Closed account shows an error")
    void depositClosed() {
        account.updateStatus("AdminAction");

        assertEquals(DEPOSIT_FAILED, controller.handleDeposit("ACC-1001", 100));
        assertEquals(1000, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SM02: deposit into a Suspended account is successful")
    void depositSuspended() {
        account.updateStatus("Violation");

        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 100));
        assertEquals(1100, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SM03: Violation locks the withdrawal at once, and Appeal unlocks it")
    void violationLocksWithdrawal() {
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 100));

        account.updateStatus("Violation");
        assertEquals(WITHDRAWAL_FAILED, controller.handleWithdrawal("ACC-1001", 100));

        account.updateStatus("Appeal");
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 100));
        assertEquals(800, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SM04: withdrawal from a Closed account shows an error")
    void withdrawClosed() {
        account.updateStatus("AdminAction");

        assertEquals(WITHDRAWAL_FAILED, controller.handleWithdrawal("ACC-1001", 100));
        assertEquals(1000, account.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SM05: transfer from a Suspended account shows an error")
    void transferFromSuspended() {
        account.updateStatus("Violation");

        assertTrue(controller.handleTransfer("ACC-1001", "ACC-2002", 100).startsWith(TRANSFER_FAILED));
        assertEquals(1000, account.getBalance(), 0.001);
        assertEquals(500, other.getBalance(), 0.001);
    }

    @Test
    @DisplayName("SM06: transfer to a Closed account shows an error")
    void transferToClosed() {
        other.updateStatus("AdminAction");

        assertTrue(controller.handleTransfer("ACC-1001", "ACC-2002", 100).startsWith(TRANSFER_FAILED));
        assertEquals(1000, account.getBalance(), 0.001);
        assertEquals(500, other.getBalance(), 0.001);
    }
}
