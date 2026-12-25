package org.example;
import java.lang.reflect.Field;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for ClientController, built up top-down in three steps.
 * The driver and the stubs live in their own files (GuiDriver, TransactionProcessorStub,
 * AccountServiceStub); this class only holds the test cases.
 *
 *   Step 3  GuiDriver -> ClientController -> TransactionProcessor -> AccountService -> Account   (real chain)
 *   Step 1  GuiDriver -> ClientController -> [TransactionProcessorStub]
 *   Step 2  GuiDriver -> ClientController -> TransactionProcessor -> [AccountServiceStub]
 *
 * Test IDs run in file order: IT-01..IT-45 step 3, IT-46..IT-52 step 1, IT-53..IT-59 step 2,
 * IT-60..IT-63 extras (safe to delete, see the banner at the end of the class).
 *
 * Rules (TA requirements document): Unverified accounts cannot deposit or withdraw, Suspended accounts
 * cannot withdraw or transfer (deposits stay allowed), Closed accounts allow nothing, a transfer is
 * limited to 1000 per transfer and 1000 per day. Transactions use the account number; the client ID
 * (ACC-XXXX) is only used to log in.
 */
public class ClientControllerIntegrationTest {

    private static final double DELTA = 0.001;
    private static final String OWN_ACCOUNT = "123456789";
    private static final String OTHER_ACCOUNT = "987654321";

    /**
     * The message every failed transfer is expected to return (bad status, amount above the balance,
     * above the per-transfer limit, or above the daily limit). It is defined once so it can be changed
     * in one place. The TA document names this message instead:
     * "Transfer failed: Check status, balance, or transfer limit ($1,000.00)"
     */
    private static final String TRANSFER_FAILED = "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";

    // ---- step 3 fixture: the real chain, no stubs ----
    private Account account;
    private AccountService service;
    private GuiDriver gui;

    @BeforeEach
    public void setUp() {
        account = new Account(1000.0, "Verified");
        service = new AccountService(account);
        TransactionProcessor processor = new TransactionProcessor(service);
        gui = new GuiDriver(new ClientController(processor, service));
        gui.setAccountNumberField(OWN_ACCOUNT);
    }

    /** A real chain around a different account, for tests that need another balance. */
    private GuiDriver guiFor(Account customAccount) {
        AccountService customService = new AccountService(customAccount);
        GuiDriver driver = new GuiDriver(
                new ClientController(new TransactionProcessor(customService), customService));
        driver.setAccountNumberField(OWN_ACCOUNT);
        return driver;
    }

    // =====================================================================
    // STEP 3: DRIVER + REAL CLASSES (the whole chain)
    // =====================================================================

    // ---------- A. Successful transactions ----------

    @Test // IT-01
    public void successfulDeposit() {
        assertEquals("Deposit successful.", gui.clickDeposit("100"));
        assertEquals(1100, account.getBalance(), DELTA);
    }

    @Test // IT-02
    public void successfulWithdrawal() {
        assertEquals("Withdrawal successful.", gui.clickWithdraw("100"));
        assertEquals(900, account.getBalance(), DELTA);
    }

    @Test // IT-03
    public void smallestValidDeposit() {
        assertEquals("Deposit successful.", gui.clickDeposit("1"));
        assertEquals(1001, account.getBalance(), DELTA);
    }

    @Test // IT-04
    public void withdrawEntireBalance() {
        assertEquals("Withdrawal successful.", gui.clickWithdraw("1000"));
        assertEquals(0, account.getBalance(), DELTA);
    }

    @Test // IT-05
    public void amountWithSurroundingSpacesIsAccepted() {
        // Double.parseDouble trims whitespace, so " 100 " is a valid amount.
        assertEquals("Deposit successful.", gui.clickDeposit(" 100 "));
        assertEquals(1100, account.getBalance(), DELTA);
    }

    @Test // IT-06
    public void uppercaseTransactionType() {
        assertEquals("Deposit successful.", gui.clickButton("DEPOSIT", "100"));
        assertEquals(1100, account.getBalance(), DELTA);
    }

    // ---------- B. Invalid input validation ----------

    @Test // IT-07
    public void decimalDepositIsRejected() {
        // Deposits and withdrawals must be whole numbers (like an ATM).
        assertEquals("Amount must be a whole number.", gui.clickDeposit("50.50"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-08
    public void decimalWithdrawalIsRejected() {
        assertEquals("Amount must be a whole number.", gui.clickWithdraw("50.50"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-09
    public void negativeDeposit() {
        assertEquals("Amount must be at least 1 pound", gui.clickDeposit("-50"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-10
    public void zeroDeposit() {
        assertEquals("Amount must be at least 1 pound", gui.clickDeposit("0"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-11
    public void negativeWithdrawal() {
        assertEquals("Amount must be at least 1 pound", gui.clickWithdraw("-50"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-12
    public void zeroWithdrawal() {
        assertEquals("Amount must be at least 1 pound", gui.clickWithdraw("0"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-13
    public void nonNumericAmount() {
        assertEquals("Amount must be a valid number.", gui.clickDeposit("abc"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-14
    public void amountWithThousandsSeparatorIsRejected() {
        assertEquals("Amount must be a valid number.", gui.clickDeposit("1,000"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-15
    public void emptyAmount() {
        assertEquals("Please enter an amount.", gui.clickDeposit(""));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-16
    public void whitespaceOnlyAmount() {
        assertEquals("Please enter an amount.", gui.clickDeposit("   "));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-17
    public void nullAmount() {
        assertEquals("Please enter an amount.", gui.clickDeposit(null));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-18
    public void nanDepositMustBeRejected() {
        // Double.parseDouble accepts "NaN", so this test finds a bug if the controller does not
        // reject non-finite numbers (fix: Double.isFinite in ClientController).
        assertEquals("Amount must be a valid number.", gui.clickDeposit("NaN"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-19
    public void nanWithdrawalMustBeRejected() {
        assertEquals("Amount must be a valid number.", gui.clickWithdraw("NaN"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-20
    public void unknownTransaction() {
        assertEquals("Unknown transaction type.", gui.clickButton("payment", "100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-21
    public void emptyTransactionType() {
        assertEquals("Unknown transaction type.", gui.clickButton("", "100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-22
    public void nullTransactionType() {
        assertEquals("Invalid transaction type or amount.", gui.clickButton(null, "100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    // ---------- C. Balance and account-status restrictions ----------

    @Test // IT-23
    public void withdrawJustOverBalance() {
        // Boundary: 1001 is the smallest whole amount above the balance.
        assertEquals("Withdrawal failed. Check account status or balance.", gui.clickWithdraw("1001"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-24
    public void withdrawMoreThanBalance() {
        assertEquals("Withdrawal failed. Check account status or balance.", gui.clickWithdraw("1200"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-25
    public void depositIntoClosedAccount() {
        service.changeStatus("Closed");
        assertEquals("Deposit failed. Check account status.", gui.clickDeposit("100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-26
    public void withdrawFromClosedAccount() {
        service.changeStatus("Closed");
        assertEquals("Withdrawal failed. Check account status or balance.", gui.clickWithdraw("100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-27
    public void withdrawFromSuspendedAccount() {
        service.changeStatus("Suspended");
        assertEquals("Withdrawal failed. Check account status or balance.", gui.clickWithdraw("100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-28   (the TA document locks only withdrawals and transfers when Suspended)
    public void depositIntoSuspendedAccountIsAllowed() {
        service.changeStatus("Suspended");
        assertEquals("Deposit successful.", gui.clickDeposit("100"));
        assertEquals(1100, account.getBalance(), DELTA);
    }

    // ---------- D. Dashboard and multi-step flows ----------

    @Test // IT-29
    public void dashboardInformation() {
        assertEquals("Balance: 1000.0 EGP | Status: Verified", gui.openDashboard());
    }

    @Test // IT-30
    public void dashboardReflectsBalanceAfterTransaction() {
        gui.clickDeposit("250");
        assertEquals("Balance: 1250.0 EGP | Status: Verified", gui.openDashboard());
    }

    @Test // IT-31
    public void dashboardUnchangedAfterFailedTransaction() {
        gui.clickWithdraw("5000");
        assertEquals("Balance: 1000.0 EGP | Status: Verified", gui.openDashboard());
    }

    @Test // IT-32
    public void multipleTransactions() {
        gui.clickDeposit("200");
        assertEquals("Withdrawal successful.", gui.clickWithdraw("100"));
        assertEquals(1100, account.getBalance(), DELTA);
    }

    // ---------- E. Account lifecycle (Unverified, Verified, Suspended, Closed) ----------

    @Test // IT-33
    public void unverifiedAccountBlocksDepositAndWithdrawal() {
        service.changeStatus("Unverified");
        assertEquals("Deposit failed. Check account status.", gui.clickDeposit("100"));
        assertEquals("Withdrawal failed. Check account status or balance.", gui.clickWithdraw("100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-34
    public void adminVerifyMovesUnverifiedToVerifiedAndUnlocksTransactions() {
        service.changeStatus("Unverified");
        assertEquals("Deposit failed. Check account status.", gui.clickDeposit("100"));   // still locked

        service.changeStatus("Verified");                                                // admin verifies
        assertEquals("Deposit successful.", gui.clickDeposit("100"));
        assertEquals(1100, account.getBalance(), DELTA);
    }

    @Test // IT-35
    public void closedAccountIsTerminalAndBlocksAllTransactions() {
        service.changeStatus("Closed");
        assertEquals("Deposit failed. Check account status.", gui.clickDeposit("100"));
        assertEquals("Withdrawal failed. Check account status or balance.", gui.clickWithdraw("100"));
        assertEquals(TRANSFER_FAILED, gui.clickTransfer(OTHER_ACCOUNT, "100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    // ---------- F. Transfer rules and the 1000 per-transfer limit ----------

    @Test // IT-36
    public void validTransferReducesBalance() {
        assertEquals("Transfer successful.", gui.clickTransfer(OTHER_ACCOUNT, "100"));
        assertEquals(900, account.getBalance(), DELTA);
    }

    @Test // IT-37
    public void transferWithEmptyRecipientRejected() {
        assertEquals("Please enter a recipient account number.", gui.clickTransfer("", "100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-38
    public void transferToOwnAccountRejected() {
        assertEquals("Cannot transfer to the same account.", gui.clickTransfer(OWN_ACCOUNT, "100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-39
    public void transferAtExactOneThousandLimitSucceeds() {
        // Boundary: exactly 1000 is allowed (only amounts above it are rejected).
        assertEquals("Transfer successful.", gui.clickTransfer(OTHER_ACCOUNT, "1000"));
        assertEquals(0, account.getBalance(), DELTA);
    }

    @Test // IT-40
    public void transferAboveOneThousandLimitFails() {
        // The balance is large enough, so the limit is the only reason for the failure.
        Account richAccount = new Account(5000.0, "Verified");
        GuiDriver richGui = guiFor(richAccount);

        assertEquals(TRANSFER_FAILED, richGui.clickTransfer(OTHER_ACCOUNT, "1001"));
        assertEquals(5000, richAccount.getBalance(), DELTA);
    }

    @Test // IT-41
    public void transferMoreThanBalanceFails() {
        // 600 is below the limit, so the balance (500) is the only reason for the failure.
        Account poorAccount = new Account(500.0, "Verified");
        GuiDriver poorGui = guiFor(poorAccount);

        assertEquals(TRANSFER_FAILED, poorGui.clickTransfer(OTHER_ACCOUNT, "600"));
        assertEquals(500, poorAccount.getBalance(), DELTA);
    }

    @Test // IT-42
    public void transferFromSuspendedAccountFails() {
        service.changeStatus("Suspended");
        assertEquals(TRANSFER_FAILED, gui.clickTransfer(OTHER_ACCOUNT, "100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-43
    public void transferFromUnverifiedAccountFails() {
        // The TA document does not mention transfers for Unverified accounts. A transfer takes money
        // out, so it is treated like a withdrawal, which is locked for Unverified.
        service.changeStatus("Unverified");
        assertEquals(TRANSFER_FAILED, gui.clickTransfer(OTHER_ACCOUNT, "100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    // ---------- G. Daily transfer limit (1000 per day in total) ----------

    @Test // IT-44
    public void dailyTransferLimitAllowsSixHundredAndFourHundredOnSameDay() {
        Account richAccount = new Account(5000.0, "Verified");
        GuiDriver richGui = guiFor(richAccount);

        assertEquals("Transfer successful.", richGui.clickTransfer(OTHER_ACCOUNT, "600"));
        assertEquals(4400, richAccount.getBalance(), DELTA);

        // 600 + 600 = 1200 is over the daily total, and a failed transfer must not use up the limit.
        assertEquals(TRANSFER_FAILED, richGui.clickTransfer(OTHER_ACCOUNT, "600"));
        assertEquals(4400, richAccount.getBalance(), DELTA);

        // 600 + 400 = 1000 is exactly the daily total, so it is allowed.
        assertEquals("Transfer successful.", richGui.clickTransfer(OTHER_ACCOUNT, "400"));
        assertEquals(4000, richAccount.getBalance(), DELTA);
    }

    @Test // IT-45
    public void dailyTransferLimitBlocksWhenCumulativeExceedsOneThousand() {
        Account richAccount = new Account(5000.0, "Verified");
        GuiDriver richGui = guiFor(richAccount);

        assertEquals("Transfer successful.", richGui.clickTransfer(OTHER_ACCOUNT, "700"));
        assertEquals(4300, richAccount.getBalance(), DELTA);

        // 700 + 301 = 1001, one over the daily total.
        assertEquals(TRANSFER_FAILED, richGui.clickTransfer(OTHER_ACCOUNT, "301"));
        assertEquals(4300, richAccount.getBalance(), DELTA);
    }

    // =====================================================================
    // STEP 1: DRIVER + CONTROLLER, with the PROCESSOR STUBBED
    // =====================================================================

    private GuiDriver guiWithProcessorStub(TransactionProcessorStub processorStub,
                                           AccountServiceStub serviceStub) {
        GuiDriver driver = new GuiDriver(new ClientController(processorStub, serviceStub));
        driver.setAccountNumberField(OWN_ACCOUNT);
        return driver;
    }

    @Test // IT-46
    public void validRequestDelegatesToProcessorExactlyOnce() {
        TransactionProcessorStub processorStub = new TransactionProcessorStub();
        processorStub.response = "Deposit successful.";
        GuiDriver g = guiWithProcessorStub(processorStub, new AccountServiceStub());

        assertEquals("Deposit successful.", g.clickDeposit("100"));

        assertEquals(1, processorStub.callCount());
        assertEquals("deposit", processorStub.receivedTypes.get(0));
        assertEquals(100.0, processorStub.receivedAmounts.get(0), DELTA);
    }

    @Test // IT-47
    public void decimalAmountIsRejectedBeforeReachingProcessor() {
        TransactionProcessorStub processorStub = new TransactionProcessorStub();
        GuiDriver g = guiWithProcessorStub(processorStub, new AccountServiceStub());

        assertEquals("Amount must be a whole number.", g.clickWithdraw("50.50"));
        assertEquals(0, processorStub.callCount());
    }

    @Test // IT-48
    public void transactionTypeIsPassedThroughUnchanged() {
        TransactionProcessorStub processorStub = new TransactionProcessorStub();
        GuiDriver g = guiWithProcessorStub(processorStub, new AccountServiceStub());

        g.clickButton("DEPOSIT", "100");

        // Normalising the case is the processor's job, not the controller's.
        assertEquals("DEPOSIT", processorStub.receivedTypes.get(0));
    }

    @Test // IT-49
    public void controllerReturnsProcessorMessageUnchanged() {
        TransactionProcessorStub processorStub = new TransactionProcessorStub();
        processorStub.response = "some processor message";
        GuiDriver g = guiWithProcessorStub(processorStub, new AccountServiceStub());

        assertEquals("some processor message", g.clickWithdraw("10"));
        assertEquals("some processor message", g.notificationBox());
    }

    @Test // IT-50
    public void nonNumericAmountNeverReachesProcessor() {
        TransactionProcessorStub processorStub = new TransactionProcessorStub();
        GuiDriver g = guiWithProcessorStub(processorStub, new AccountServiceStub());

        assertEquals("Amount must be a valid number.", g.clickDeposit("abc"));
        assertEquals(0, processorStub.callCount());
    }

    @Test // IT-51
    public void emptyAmountNeverReachesProcessor() {
        TransactionProcessorStub processorStub = new TransactionProcessorStub();
        GuiDriver g = guiWithProcessorStub(processorStub, new AccountServiceStub());

        assertEquals("Please enter an amount.", g.clickDeposit(""));
        assertEquals("Please enter an amount.", g.clickDeposit(null));
        assertEquals(0, processorStub.callCount());
    }

    @Test // IT-52
    public void dashboardReadsBalanceAndStatusFromService() {
        AccountServiceStub serviceStub = new AccountServiceStub();
        serviceStub.balance = 500.5;
        serviceStub.status = "Suspended";
        GuiDriver g = guiWithProcessorStub(new TransactionProcessorStub(), serviceStub);

        assertEquals("Balance: 500.5 EGP | Status: Suspended", g.openDashboard());
        assertEquals(1, serviceStub.getBalanceCalls);
        assertEquals(1, serviceStub.getStatusCalls);
    }

    // =====================================================================
    // STEP 2: DRIVER + CONTROLLER + REAL PROCESSOR, with the SERVICE STUBBED
    // =====================================================================

    private GuiDriver guiWithServiceStub(AccountServiceStub serviceStub) {
        TransactionProcessor realProcessor = new TransactionProcessor(serviceStub);
        GuiDriver driver = new GuiDriver(new ClientController(realProcessor, serviceStub));
        driver.setAccountNumberField(OWN_ACCOUNT);
        return driver;
    }

    @Test // IT-53
    public void depositCallsServiceDepositAndReportsSuccess() {
        AccountServiceStub serviceStub = new AccountServiceStub();
        serviceStub.depositResult = true;
        GuiDriver g = guiWithServiceStub(serviceStub);

        assertEquals("Deposit successful.", g.clickDeposit("100"));

        assertEquals(1, serviceStub.depositCalls.size());
        assertEquals(100.0, serviceStub.depositCalls.get(0), DELTA);
    }

    @Test // IT-54
    public void serviceRefusingDepositProducesFailureMessage() {
        AccountServiceStub serviceStub = new AccountServiceStub();
        serviceStub.depositResult = false;
        GuiDriver g = guiWithServiceStub(serviceStub);

        assertEquals("Deposit failed. Check account status.", g.clickDeposit("100"));
    }

    @Test // IT-55
    public void serviceRefusingWithdrawalProducesFailureMessage() {
        AccountServiceStub serviceStub = new AccountServiceStub();
        serviceStub.withdrawResult = false;
        GuiDriver g = guiWithServiceStub(serviceStub);

        assertEquals("Withdrawal failed. Check account status or balance.", g.clickWithdraw("100"));

        assertEquals(1, serviceStub.withdrawCalls.size());
        assertEquals(100.0, serviceStub.withdrawCalls.get(0), DELTA);
    }

    @Test // IT-56
    public void invalidAmountNeverReachesService() {
        AccountServiceStub serviceStub = new AccountServiceStub();
        GuiDriver g = guiWithServiceStub(serviceStub);

        g.clickDeposit("-50");
        g.clickWithdraw("0");

        assertEquals(0, serviceStub.totalCalls());
    }

    @Test // IT-57
    public void transferToOwnAccountAndUnknownTypesNeverReachService() {
        AccountServiceStub serviceStub = new AccountServiceStub();
        GuiDriver g = guiWithServiceStub(serviceStub);

        g.clickTransfer(OWN_ACCOUNT, "100");   // rejected: same account
        g.clickButton("payment", "100");       // rejected: unknown type

        assertTrue(serviceStub.depositCalls.isEmpty());
        assertTrue(serviceStub.withdrawCalls.isEmpty());
        assertEquals(0, serviceStub.totalCalls());
    }

    @Test // IT-58
    public void validTransferCallsServiceWithdraw() {
        AccountServiceStub serviceStub = new AccountServiceStub();
        serviceStub.withdrawResult = true;
        GuiDriver g = guiWithServiceStub(serviceStub);

        assertEquals("Transfer successful.", g.clickTransfer(OTHER_ACCOUNT, "100"));

        assertEquals(1, serviceStub.withdrawCalls.size());
        assertEquals(100.0, serviceStub.withdrawCalls.get(0), DELTA);
    }

    @Test // IT-59
    public void transferAboveLimitNeverReachesService() {
        AccountServiceStub serviceStub = new AccountServiceStub();
        GuiDriver g = guiWithServiceStub(serviceStub);

        assertEquals(TRANSFER_FAILED, g.clickTransfer(OTHER_ACCOUNT, "1001"));

        assertTrue(serviceStub.withdrawCalls.isEmpty());
    }

    // #####################################################################################
    // ###  EXTRA TESTS (IT-60 to IT-63):

    @Test // IT-60
    public void dashboardShowsStatusAfterStatusChange() {
        // Service -> controller link with real data: the dashboard follows a status change.
        gui.clickDeposit("250");
        service.changeStatus("Suspended");
        assertEquals("Balance: 1250.0 EGP | Status: Suspended", gui.openDashboard());
        service.changeStatus("Closed");
        assertEquals("Balance: 1250.0 EGP | Status: Closed", gui.openDashboard());
    }

    @Test // IT-61
    public void failedTransactionInTheMiddleDoesNotChangeState() {
        gui.clickDeposit("200");                                              // balance 1200
        assertEquals("Withdrawal failed. Check account status or balance.",
                gui.clickWithdraw("5000"));                                   // fails, balance stays 1200
        assertEquals("Withdrawal successful.", gui.clickWithdraw("500"));     // balance 700
        assertEquals(700, account.getBalance(), DELTA);
        assertEquals("Balance: 700.0 EGP | Status: Verified", gui.openDashboard());
    }

    @Test // IT-62
    public void depositRejectedWhenAccountNumberIsEmpty() {
        gui.setAccountNumberField("");
        assertEquals("Please enter an account number.", gui.clickDeposit("100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-63
    public void withdrawRejectedWhenAccountNumberIsEmpty() {
        gui.setAccountNumberField("");
        assertEquals("Please enter an account number.", gui.clickWithdraw("100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-64
    public void transferWithEmptyRecipientNeverReachesService() {
        AccountServiceStub serviceStub = new AccountServiceStub();
        GuiDriver g = guiWithServiceStub(serviceStub);

        assertEquals("Please enter a recipient account number.", g.clickTransfer("", "100"));
        assertEquals(0, serviceStub.totalCalls());
    }

    @Test // IT-65
    public void transferToInvalidAccountNumberRejected() {
        for (String recipient : new String[] {"12345678", "1234567890", "abcdefghi"}) {
            assertEquals("Recipient account number must be 9 digits.", gui.clickTransfer(recipient, "100"));
        }
        assertEquals(1000, account.getBalance());
    }

    @Test // IT-66
    public void dailyTransferLimitResetsOnANewDay() throws Exception {
        Account richAccount = new Account(5000.0, "Verified");
        AccountService richService = new AccountService(richAccount);
        TransactionProcessor processor = new TransactionProcessor(richService);
        GuiDriver richGui = new GuiDriver(new ClientController(processor, richService));

        // Use up today's limit
        assertEquals("Transfer successful.", richGui.clickTransfer(OTHER_ACCOUNT, "1000"));
        assertEquals(TRANSFER_FAILED, richGui.clickTransfer(OTHER_ACCOUNT, "1"));

        // Pretend those transfers happened yesterday
        Field transferDay = TransactionProcessor.class.getDeclaredField("transferDay");
        transferDay.setAccessible(true);
        transferDay.set(processor, LocalDate.now().minusDays(1));

        // New day: the full limit is available again, but only once
        assertEquals("Transfer successful.", richGui.clickTransfer(OTHER_ACCOUNT, "1000"));
        assertEquals(TRANSFER_FAILED, richGui.clickTransfer(OTHER_ACCOUNT, "1"));
        assertEquals(3000, richAccount.getBalance());
    }

    //three extra tests for better coverage
    @Test // IT-67
    public void transferWithNullRecipientRejected() {
        assertEquals("Please enter a recipient account number.", gui.clickTransfer(null, "100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-68
    public void depositAndWithdrawalRejectedWhenAccountNumberIsNull() {
        gui.setAccountNumberField(null);
        assertEquals("Please enter an account number.", gui.clickDeposit("100"));
        assertEquals("Please enter an account number.", gui.clickWithdraw("100"));
        assertEquals(1000, account.getBalance(), DELTA);
    }

    @Test // IT-69
    public void fractionWithoutDecimalPointIsRejected() {
        // Java reads "15e-1" as 1.5, so the text has no "." but the number is still not whole.
        assertEquals("Amount must be a whole number.", gui.clickDeposit("15e-1"));
        assertEquals("Amount must be a whole number.", gui.clickWithdraw("15e-1"));
        assertEquals(1000, account.getBalance(), DELTA);
    }
}



