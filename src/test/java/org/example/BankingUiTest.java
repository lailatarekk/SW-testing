package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Path;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UI tests for login.html, admin.html and banking_dashboard.html.
 *
 * Every test opens a new Chrome window, so it always starts with the same three clients:
 *   ACC-1001  John Doe      1000  Verified
 *   ACC-1002  Sara Ali      2500  Unverified
 *   ACC-1003  Omar Hassan    500  Suspended
 */
public class BankingUiTest {

    private WebDriver driver;

    @BeforeEach
    public void openBrowser() {
        driver = new ChromeDriver();
        openPage("login.html");
    }

    @AfterEach
    public void closeBrowser() {
        driver.quit();
    }

    // ==================== HELPER METHODS ====================

    private void openPage(String page) {
        driver.get(Path.of("src/test/resources/" + page).toUri().toString());
    }

    private void type(String id, String text) {
        WebElement field = driver.findElement(By.id(id));
        field.clear();
        field.sendKeys(text);
    }

    private void click(String id) {
        driver.findElement(By.id(id)).click();
    }

    private String textOf(String id) {
        return driver.findElement(By.id(id)).getText();
    }

    /** Reads what is inside an input box. */
    private String valueOf(String id) {
        return driver.findElement(By.id(id)).getDomProperty("value");
    }

    private String balance() {
        return valueOf("balance");
    }

    private boolean isEnabled(String id) {
        return driver.findElement(By.id(id)).isEnabled();
    }

    /** Fills the login form and presses Login. */
    private void login(String clientId, String password, String role) {
        openPage("login.html");
        type("clientId", clientId);
        type("password", password);
        if (!role.isEmpty()) {
            driver.findElement(By.cssSelector("input[value='" + role + "']")).click();
        }
        click("loginBtn");
    }

    private void waitForPage(String page) {
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.urlContains(page));
    }

    private void loginAsClient(String clientId) {
        login(clientId, "pass1", "Client");
        waitForPage("banking_dashboard.html");
    }

    private void loginAsAdmin() {
        login("ACC-9000", "pass1", "Administrator");
        waitForPage("admin.html");
    }

    /** Finds a button (Verify, Suspend, Appeal, Close) in the row of one client. */
    private WebElement adminButton(String clientId, String button) {
        return driver.findElement(By.xpath("//tr[td='" + clientId + "']//button[text()='" + button + "']"));
    }

    /** Reads the background colour of a status label on the admin page. */
    private String colourOfStatus(String status) {
        return driver.findElement(By.xpath("//td/span[text()='" + status + "']")).getCssValue("background-color");
    }

    private String deposit(String amount) {
        type("amount", amount);
        click("depositBtn");
        return textOf("notification");
    }

    private String withdraw(String amount) {
        type("amount", amount);
        click("withdrawBtn");
        return textOf("notification");
    }

    private String transfer(String recipient, String amount) {
        type("recipient", recipient);
        type("amount", amount);
        click("transferBtn");
        return textOf("notification");
    }

    // ==================== LOGIN PAGE ====================

    @Test // UI-01
    public void clientLoginOpensDashboard() {
        loginAsClient("ACC-1001");
        assertEquals("Verified", textOf("statusLabel"));
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-02
    public void adminLoginOpensAdminPage() {
        loginAsAdmin();
        assertTrue(driver.getCurrentUrl().contains("admin.html"));
    }

    @Test // UI-03
    public void emptyClientIdIsRejected() {
        login("", "pass1", "Client");
        assertEquals("Client ID cannot be blank.", textOf("clientIdErr"));
    }

    @Test // UI-04
    public void wrongClientIdFormatIsRejected() {
        login("ACC-12", "pass1", "Client");
        assertEquals("Invalid format. Expected format: ACC-XXXX.", textOf("clientIdErr"));
    }

    @Test // UI-05
    public void shortPasswordIsRejected() {
        login("ACC-1001", "abc", "Client");
        assertEquals("Password must be at least 4 characters long.", textOf("passwordErr"));
    }

    @Test // UI-06
    public void missingRoleIsRejected() {
        login("ACC-1001", "pass1", "");
        assertEquals("Please select a user role.", textOf("roleErr"));
    }

    // ==================== ADMIN PAGE: THE SIX LEGAL TRANSITIONS ====================

    @Test // UI-07
    public void unverifiedToVerified() {
        loginAsAdmin();
        adminButton("ACC-1002", "Verify").click();
        assertEquals("ACC-1002 transitioned from Unverified to Verified (Verify).", textOf("notification"));
    }

    @Test // UI-08
    public void unverifiedToClosed() {
        loginAsAdmin();
        adminButton("ACC-1002", "Close").click();
        assertEquals("ACC-1002 transitioned from Unverified to Closed (Close).", textOf("notification"));
    }

    @Test // UI-09
    public void verifiedToSuspended() {
        loginAsAdmin();
        adminButton("ACC-1001", "Suspend").click();
        assertEquals("ACC-1001 transitioned from Verified to Suspended (Suspend).", textOf("notification"));
    }

    @Test // UI-10
    public void verifiedToClosed() {
        loginAsAdmin();
        adminButton("ACC-1001", "Close").click();
        assertEquals("ACC-1001 transitioned from Verified to Closed (Close).", textOf("notification"));
    }

    @Test // UI-11
    public void suspendedToVerified() {
        loginAsAdmin();
        adminButton("ACC-1003", "Appeal").click();
        assertEquals("ACC-1003 transitioned from Suspended to Verified (Appeal).", textOf("notification"));
    }

    @Test // UI-12
    public void suspendedToClosed() {
        loginAsAdmin();
        adminButton("ACC-1003", "Close").click();
        assertEquals("ACC-1003 transitioned from Suspended to Closed (Close).", textOf("notification"));
    }

    // ==================== ADMIN PAGE: ILLEGAL TRANSITIONS ARE DISABLED ====================

    @Test // UI-13
    public void unverifiedCannotBeSuspendedOrAppealed() {
        loginAsAdmin();
        assertFalse(adminButton("ACC-1002", "Suspend").isEnabled());
        assertFalse(adminButton("ACC-1002", "Appeal").isEnabled());
    }

    @Test // UI-14
    public void verifiedCannotBeVerifiedOrAppealed() {
        loginAsAdmin();
        assertFalse(adminButton("ACC-1001", "Verify").isEnabled());
        assertFalse(adminButton("ACC-1001", "Appeal").isEnabled());
    }

    @Test // UI-15
    public void suspendedCannotBeVerifiedOrSuspended() {
        loginAsAdmin();
        assertFalse(adminButton("ACC-1003", "Verify").isEnabled());
        assertFalse(adminButton("ACC-1003", "Suspend").isEnabled());
    }

    @Test // UI-16
    public void closedAccountHasNoActions() {
        loginAsAdmin();
        adminButton("ACC-1001", "Close").click();
        assertFalse(adminButton("ACC-1001", "Verify").isEnabled());
        assertFalse(adminButton("ACC-1001", "Suspend").isEnabled());
        assertFalse(adminButton("ACC-1001", "Appeal").isEnabled());
        assertFalse(adminButton("ACC-1001", "Close").isEnabled());
    }

    // ==================== DASHBOARD: BUTTONS IN EACH STATE ====================

    @Test // UI-17
    public void verifiedClientCanDoEverything() {
        loginAsClient("ACC-1001");
        assertTrue(isEnabled("depositBtn"));
        assertTrue(isEnabled("withdrawBtn"));
        assertTrue(isEnabled("transferBtn"));
    }

    @Test // UI-18
    public void unverifiedClientCanDoNothing() {
        loginAsClient("ACC-1002");
        assertFalse(isEnabled("depositBtn"));
        assertFalse(isEnabled("withdrawBtn"));
        assertFalse(isEnabled("transferBtn"));
    }

    @Test // UI-19
    public void suspendedClientCanOnlyDeposit() {
        loginAsClient("ACC-1003");
        assertTrue(isEnabled("depositBtn"));
        assertFalse(isEnabled("withdrawBtn"));
        assertFalse(isEnabled("transferBtn"));
        assertEquals("Deposit successful.", deposit("100"));
        assertEquals("$600.00", balance());
    }

    @Test // UI-20
    public void closedClientCanDoNothing() {
        loginAsAdmin();
        adminButton("ACC-1001", "Close").click();
        loginAsClient("ACC-1001");
        assertEquals("Closed", textOf("statusLabel"));
        assertFalse(isEnabled("depositBtn"));
        assertFalse(isEnabled("withdrawBtn"));
        assertFalse(isEnabled("transferBtn"));
    }

    // ==================== DASHBOARD: TRANSACTIONS ====================

    @Test // UI-21
    public void depositIncreasesBalance() {
        loginAsClient("ACC-1001");
        assertEquals("Deposit successful.", deposit("100"));
        assertEquals("$1,100.00", balance());
    }

    @Test // UI-22
    public void withdrawDecreasesBalance() {
        loginAsClient("ACC-1001");
        assertEquals("Withdrawal successful.", withdraw("100"));
        assertEquals("$900.00", balance());
    }

    @Test // UI-23
    public void withdrawMoreThanBalanceIsRefused() {
        loginAsClient("ACC-1001");
        assertTrue(withdraw("1001").startsWith("Withdrawal failed."));
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-24
    public void lettersAreNotAnAmount() {
        loginAsClient("ACC-1001");
        assertEquals("Amount must be a valid number.", deposit("abc"));
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-25
    public void transferOfExactlyTheLimitSucceeds() {
        loginAsClient("ACC-1001");
        assertEquals("Transfer successful.", transfer("987654321", "1000"));
        assertEquals("$0.00", balance());
    }

    @Test // UI-26
    public void transferAboveTheLimitIsRefused() {
        // ACC-1002 has 2500, so the 1000 limit is the only reason to refuse 1001.
        loginAsAdmin();
        adminButton("ACC-1002", "Verify").click();
        loginAsClient("ACC-1002");
        assertTrue(transfer("987654321", "1001").startsWith("Transfer failed"));
        assertEquals("$2,500.00", balance());
    }

    // ==================== TESTS THAT FIND DEFECTS (these fail on the current pages) ====================

    @Test // UI-27, defect B4
    public void transferWithoutRecipientIsRejected() {
        loginAsClient("ACC-1001");
        assertEquals("Please enter a recipient account number.", transfer("", "100"));
    }

    @Test // UI-28, defect B4
    public void transferToOwnAccountIsRejected() {
        loginAsClient("ACC-1001");
        assertEquals("Cannot transfer to the same account.", transfer("123456789", "100"));
    }

    @Test // UI-29, defect B2
    public void dailyLimitStaysAfterReload() {
        loginAsAdmin();
        adminButton("ACC-1002", "Verify").click();
        loginAsClient("ACC-1002");
        assertEquals("Transfer successful.", transfer("987654321", "1000"));
        driver.navigate().refresh();
        assertTrue(transfer("987654321", "1000").startsWith("Transfer failed"));
    }

    @Test // UI-30, defect B3
    public void clientCannotReopenClosedAccount() {
        loginAsAdmin();
        adminButton("ACC-1001", "Close").click();
        loginAsClient("ACC-1001");
        driver.findElement(By.id("statusSelect")).sendKeys("Verified");
        click("applyStatusBtn");
        assertEquals("Closed", textOf("statusLabel"));
    }

    @Test // UI-31, defect B1
    public void clientCannotOpenAdminPage() {
        loginAsClient("ACC-1001");
        openPage("admin.html");
        assertFalse(driver.getCurrentUrl().contains("admin.html"));
    }

    @Test // UI-32, defect B7
    public void decimalDepositIsRejected() {
        loginAsClient("ACC-1001");
        assertEquals("Amount must be a whole number.", deposit("50.50"));
    }

    @Test // UI-33, defect B5
    public void unregisteredClientDoesNotSeeAnotherAccount() {
        // ACC-9999 is not one of the three clients.
        loginAsClient("ACC-9999");
        assertNotEquals("John Doe", valueOf("clientName"));
    }

    @Test // UI-34, defect B6
    public void eachClientHasADifferentAccountNumber() {
        loginAsClient("ACC-1001");
        String johnsNumber = valueOf("accountNumber");
        loginAsClient("ACC-1002");
        String sarasNumber = valueOf("accountNumber");
        assertNotEquals(johnsNumber, sarasNumber);
    }

    @Test // UI-35, defect B8
    public void balanceCannotBeEdited() {
        loginAsClient("ACC-1001");
        assertNotNull(driver.findElement(By.id("balance")).getDomAttribute("readonly"));
    }

    @Test // UI-36, defect B9
    public void disabledButtonsHaveTheSameColour() {
        // For an Unverified client both Suspend and Appeal are disabled.
        loginAsAdmin();
        String appealColour = adminButton("ACC-1002", "Appeal").getCssValue("background-color");
        String suspendColour = adminButton("ACC-1002", "Suspend").getCssValue("background-color");
        assertEquals(appealColour, suspendColour);
    }

    @Test // UI-37, defect B1
    public void dashboardNeedsLogin() {
        openPage("banking_dashboard.html");
        assertFalse(driver.getCurrentUrl().contains("banking_dashboard.html"));
    }

    // ==================== EXTRA CHECKS ====================

    @Test // UI-38
    public void longPasswordIsRejected() {
        login("ACC-1001", "abcd12345", "Client");
        assertEquals("Password cannot exceed 8 characters.", textOf("passwordErr"));
    }

    @Test // UI-39
    public void specialCharactersInPasswordAreRejected() {
        login("ACC-1001", "ab-12", "Client");
        assertEquals("Password must contain alphanumeric characters only.", textOf("passwordErr"));
    }

    @Test // UI-40
    public void zeroDepositIsRejected() {
        loginAsClient("ACC-1001");
        assertTrue(deposit("0").startsWith("Amount must be at least 1 pound"));
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-41
    public void negativeDepositIsRejected() {
        loginAsClient("ACC-1001");
        assertTrue(deposit("-50").startsWith("Amount must be at least 1 pound"));
        assertEquals("$1,000.00", balance());
    }

    @Test // UI-42
    public void adminActionIsWrittenInAuditLog() {
        loginAsAdmin();
        adminButton("ACC-1001", "Suspend").click();
        assertTrue(textOf("auditLog").contains("ACC-1001 transitioned from Verified to Suspended (Suspend)."));
    }

    @Test // UI-43
    public void eachStatusHasItsOwnColour() {
        loginAsAdmin();
        // A Set keeps only different values, so 4 colours means that all of them are different.
        Set<String> colours = new HashSet<>();
        colours.add(colourOfStatus("Verified"));
        colours.add(colourOfStatus("Unverified"));
        colours.add(colourOfStatus("Suspended"));
        adminButton("ACC-1001", "Close").click();
        colours.add(colourOfStatus("Closed"));
        assertEquals(4, colours.size());
    }

    @Test // UI-44
    public void suspendLocksAnOpenDashboard() {
        // Tab 1: the client has the dashboard open.
        loginAsClient("ACC-1001");
        String clientTab = driver.getWindowHandle();
        assertTrue(isEnabled("withdrawBtn"));

        // Tab 2: the admin suspends the account.
        driver.switchTo().newWindow(WindowType.TAB);
        loginAsAdmin();
        adminButton("ACC-1001", "Suspend").click();

        // Back to tab 1: it changes by itself, without a reload.
        driver.switchTo().window(clientTab);
        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.textToBe(By.id("statusLabel"), "Suspended"));
        assertFalse(isEnabled("withdrawBtn"));
        assertFalse(isEnabled("transferBtn"));
    }
}