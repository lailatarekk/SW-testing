package org.example;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.Select;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;



public class ClientDashboardUITest {

    private static WebDriver driver;
    private static String pageUrl;

    @AfterEach
    void saveScreenshot(TestInfo info) throws java.io.IOException {
        java.io.File src = ((org.openqa.selenium.TakesScreenshot) driver)
                .getScreenshotAs(org.openqa.selenium.OutputType.FILE);
        java.nio.file.Path dir = java.nio.file.Path.of("target", "screenshots");
        java.nio.file.Files.createDirectories(dir);
        java.nio.file.Files.copy(src.toPath(),
                dir.resolve(info.getDisplayName().replace("()", "") + ".png"),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    @BeforeAll
    static void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        pageUrl = Path.of("src", "test", "resources", "banking_dashboard.html")
                .toAbsolutePath().toUri().toString();
    }

    @AfterAll
    static void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @BeforeEach
    void openFreshPage() {
        driver.get(pageUrl);
    }

    // ---------- helpers ----------

    private WebElement el(String id) {
        return driver.findElement(By.id(id));
    }

    private void typeAmount(String amount) {
        WebElement field = el("amount");
        field.clear();
        if (!amount.isEmpty()) {
            field.sendKeys(amount);
        }
    }

    private void submit(String buttonId, String amount) {
        typeAmount(amount);
        el(buttonId).click();
    }

    private void transfer(String recipient, String amount) {
        WebElement field = el("recipient");
        field.clear();
        if (!recipient.isEmpty()) {
            field.sendKeys(recipient);
        }
        submit("transferBtn", amount);
    }

    private String notification() {
        return el("notification").getText().trim();
    }

    private String balance() {
        return el("balance").getDomProperty("value");
    }

    private String status() {
        return el("statusLabel").getText().trim();
    }

    private void setStatus(String newStatus) {
        new Select(el("statusSelect")).selectByVisibleText(newStatus);
        el("applyStatusBtn").click();
    }

    private void assertEnabled(boolean deposit, boolean withdraw, boolean transfer, boolean statement) {
        assertEquals(deposit, el("depositBtn").isEnabled(), "Deposit button");
        assertEquals(withdraw, el("withdrawBtn").isEnabled(), "Withdraw button");
        assertEquals(transfer, el("transferBtn").isEnabled(), "Transfer button");
        assertEquals(statement, el("statementBtn").isEnabled(), "View Statement button");
    }

    // ---------- A. Components and initial state ----------

    @Test // UI-01
    void pageTitleAndHeading() {
        assertEquals("Client Account", driver.getTitle());
        assertEquals("Client Account", driver.findElement(By.tagName("h1")).getText().trim());
    }

    @Test // UI-02
    void clientNameAndAccountNumberShown() {
        assertEquals("John Doe", el("clientName").getDomProperty("value"));
        assertEquals("123456789", el("accountNumber").getDomProperty("value"));
    }

    @Test // UI-03
    void initialBalanceShown() {
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-04
    void initialStatusIsVerified() {
        assertEquals("Verified", status());
    }

    @Test // UI-05
    void fourActionButtonsPresent() {
        assertEquals("Deposit", el("depositBtn").getText().trim());
        assertEquals("Withdraw", el("withdrawBtn").getText().trim());
        assertEquals("Transfer", el("transferBtn").getText().trim());
        assertEquals("View Statement", el("statementBtn").getText().trim());
    }

    @Test // UI-06
    void notificationBoxEmptyInitially() {
        assertTrue(el("notification").isDisplayed());
        assertEquals("", notification());
    }



    // ---------- B. Button state per account status ----------

    @Test // UI-08
    void verifiedEnablesAllButtons() {
        assertEnabled(true, true, true, true);
    }

    @Test // UI-09
    void suspendedAllowsViewOnly() {
        setStatus("Suspended");
        assertEnabled(false, false, false, true);
    }

    @Test // UI-10
    void closedAllowsViewOnly() {
        setStatus("Closed");
        assertEnabled(false, false, false, true);
    }

    @Test // UI-11
    void statusLabelShowsSuspended() {
        setStatus("Suspended");
        assertEquals("Suspended", status());
    }

    @Test // UI-12
    void statusLabelShowsClosed() {
        setStatus("Closed");
        assertEquals("Closed", status());
    }

    @Test // UI-13
    void restoringVerifiedReenablesButtons() {
        setStatus("Suspended");
        setStatus("Verified");
        assertEquals("Verified", status());
        assertEnabled(true, true, true, true);
    }

    // ---------- C. Transactions and input validation ----------

    @Test // UI-14
    void validDeposit() {
        submit("depositBtn", "100");
        assertEquals("Deposit successful.", notification());
        assertEquals("$1,100.00", balance());
    }

    @Test // UI-15
    void validWithdrawal() {
        submit("withdrawBtn", "100");
        assertEquals("Withdrawal successful.", notification());
        assertEquals("$900.00", balance());
    }

    @Test // UI-16
    void decimalDeposit() {
        submit("depositBtn", "50.50");
        assertEquals("Deposit successful.", notification());
        assertEquals("$1,050.50", balance());
    }

    @Test // UI-17
    void withdrawEntireBalance() {
        submit("withdrawBtn", "1000");
        assertEquals("Withdrawal successful.", notification());
        assertEquals("$0.00", balance());
    }

    @Test // UI-18
    void emptyAmount() {
        submit("depositBtn", "");
        assertEquals("Please enter an amount.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-19
    void whitespaceOnlyAmount() {
        submit("depositBtn", "   ");
        assertEquals("Please enter an amount.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-20
    void nonNumericAmount() {
        submit("depositBtn", "abc");
        assertEquals("Amount must be a valid number.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-21
    void thousandsSeparatorRejected() {
        submit("depositBtn", "1,000");
        assertEquals("Amount must be a valid number.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-22
    void negativeAmount() {
        submit("depositBtn", "-50");
        assertEquals("Amount must be at least 1 pound.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-23
    void zeroAmount() {
        submit("withdrawBtn", "0");
        assertEquals("Amount must be at least 1 pound.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-24
    void withdrawMoreThanBalance() {
        submit("withdrawBtn", "1200");
        assertEquals("Withdrawal failed. Check account balance.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-25
    void validTransferReducesBalance() {
        transfer("987654321", "100");
        assertEquals("Transfer successful.", notification());
        assertEquals("$900.00", balance());
    }

    @Test // UI-26
    void transferWithEmptyAmount() {
        submit("transferBtn", "");
        assertEquals("Please enter an amount.", notification());
    }

    // ---------- C2. Transfer (own account number is 123456789) ----------

    @Test // UI-36
    void transferToOwnAccountRejected() {
        transfer("123456789", "100");
        assertEquals("Cannot transfer to the same account.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-37
    void transferWithEmptyRecipientRejected() {
        transfer("", "100");
        assertEquals("Please enter a recipient account number.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-38
    void transferToShortRecipientRejected() {
        transfer("12345", "100");
        assertEquals("Recipient account number must be 9 digits.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-39
    void transferToNonNumericRecipientRejected() {
        transfer("abcdefghi", "100");
        assertEquals("Recipient account number must be 9 digits.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-40
    void transferMoreThanBalanceRejected() {
        transfer("987654321", "1200");
        assertEquals("Transfer failed. Check account status or balance.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-41
    void transferEntireBalance() {
        transfer("987654321", "1000");
        assertEquals("Transfer successful.", notification());
        assertEquals("$0.00", balance());
    }

    @Test // UI-42
    void transferAppearsInStatement() {
        transfer("987654321", "100");
        el("statementBtn").click();
        List<WebElement> items = driver.findElements(By.cssSelector("#statementList li"));
        assertEquals(1, items.size());
        assertEquals("Transfer to 987654321: $100.00 - Successful", items.get(0).getText().trim());
    }

    // Transfer limit: 100,000 per transfer, checked before the balance.

    @Test // UI-43
    void transferAboveLimitRejected() {
        transfer("987654321", "100001");
        assertEquals("Transfer limit exceeded. Maximum per transfer is 100,000.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-44
    void transferExactlyAtLimitAccepted() {
        submit("depositBtn", "500000");   // balance becomes $501,000.00
        transfer("987654321", "100000");
        assertEquals("Transfer successful.", notification());
        assertEquals("$401,000.00", balance());
    }

    // ---------- D. Feedback and statement ----------

    @Test // UI-27
    void notificationShowsLatestMessageOnly() {
        submit("depositBtn", "abc");
        assertEquals("Amount must be a valid number.", notification());
        submit("depositBtn", "100");
        assertEquals("Deposit successful.", notification());
    }

    @Test // UI-28
    void statementHiddenUntilRequestedThenShowsEmptyMessage() {
        assertFalse(el("statement").isDisplayed());
        el("statementBtn").click();
        assertTrue(el("statement").isDisplayed());
        List<WebElement> items = driver.findElements(By.cssSelector("#statementList li"));
        assertEquals(1, items.size());
        assertEquals("No transactions yet.", items.get(0).getText().trim());
    }

    @Test // UI-29
    void statementListsAllTransactions() {
        submit("withdrawBtn", "5000");   // fails, but must still be listed
        submit("depositBtn", "100");
        submit("withdrawBtn", "50");
        el("statementBtn").click();
        List<WebElement> items = driver.findElements(By.cssSelector("#statementList li"));
        assertEquals(3, items.size());
        assertEquals("Withdrawal: $5,000.00 - Failed", items.get(0).getText().trim());
        assertEquals("Deposit: $100.00 - Successful", items.get(1).getText().trim());
        assertEquals("Withdrawal: $50.00 - Successful", items.get(2).getText().trim());
    }

    @Test // UI-30
    void statementAvailableWhenSuspended() {
        setStatus("Suspended");
        el("statementBtn").click();
        assertTrue(el("statement").isDisplayed());
    }

    // ---------- E. BUG-UI-01, 02, 03: fail on banking_dashboard.html, pass on banking_dashboard_fixed.html ----------
    // UI-31 and UI-33: the backend accepts "NaN" and any text that parses to a non-finite
    // number (Double.parseDouble), and the GUI has no client-side validation, so the
    // corrupted balance is shown to the user.
    // UI-32 covers BUG-UI-02: the page refuses a deposit above the 1,000,000 limit with the
    // wrong message. Expected: "Invalid transaction type or amount." (assumption A9).

    @Test // UI-31
    void nanDepositMustBeRejected() {
        submit("depositBtn", "NaN");
        assertEquals("Amount must be a valid number.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-32
    void depositAboveOneMillionMustBeRejectedAsInvalid() {
        submit("depositBtn", "1500000");   // above the 1,000,000 deposit limit
        assertEquals("Invalid transaction type or amount.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-33
    void exponentOverflowMustBeRejected() {
        submit("depositBtn", "1e400");   // parses to Infinity
        assertEquals("Amount must be a valid number.", notification());
        assertEquals("$1,000.00", balance());
    }

    // ---------- F. BUG-UI-06, 05: fail on banking_dashboard.html, pass on banking_dashboard_fixed.html ----------
    // Amounts must be plain decimals with at most two decimal places (assumption A8).

    @Test // UI-34
    void suffixedNumberMustBeRejected() {
        submit("depositBtn", "100d");
        assertEquals("Amount must be a valid number.", notification());
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-35
    void subCentAmountMustBeRejected() {
        submit("depositBtn", "0.004");
        assertEquals("Amount can have at most 2 decimal place.", notification());
        assertEquals("$1,000.00", balance());
    }
    @Test
    void amountBelowOnePoundRejected() {
        submit("depositBtn", "0.5");
        assertEquals("Amount must be at least 1 pound.", notification());
        assertEquals("$1,000.00", balance());
    }

}