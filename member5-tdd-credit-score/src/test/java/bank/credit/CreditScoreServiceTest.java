package bank.credit;

import bank.account.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// these tests were written before the code
class CreditScoreServiceTest {

    private CreditScoreService service;
    private Account account;

    @BeforeEach
    void setUp() {
        service = new CreditScoreService();
        account = new Account(1000, "Verified");
    }

    // ---------- Cycle 1: the score must be from 300 to 850 ----------

    @ParameterizedTest(name = "TC-01 score {0} is invalid")
    @ValueSource(ints = {-1, 0, 299, 851, 1000})
    void invalidScoreThrows(int score) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.checkCredit(account, score, 1000));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", error.getMessage());
    }

    @ParameterizedTest(name = "TC-02 score {0} is invalid for a small amount too")
    @ValueSource(ints = {299, 851})
    void invalidScoreThrowsForSmallAmount(int score) {
        assertThrows(IllegalArgumentException.class, () -> service.checkCredit(account, score, 100));
    }

    // ---------- Cycle 2: the credit score rule ----------

    @ParameterizedTest(name = "TC-03 score {0}, amount {1} is approved")
    @CsvSource({"300, 0.01", "300, 500", "450, 250", "599, 499.99", "599, 500", "850, 500"})
    void smallAmountIsApprovedForAnyValidScore(int score, double amount) {
        CreditDecision decision = service.checkCredit(account, score, amount);
        assertTrue(decision.approved());
        assertEquals("Credit check approved.", decision.message());
    }

    @ParameterizedTest(name = "TC-04 score {0}, amount {1} is approved")
    @CsvSource({"600, 500.01", "600, 501", "601, 501", "700, 5000", "850, 501"})
    void bigAmountIsApprovedForGoodScore(int score, double amount) {
        CreditDecision decision = service.checkCredit(account, score, amount);
        assertTrue(decision.approved());
        assertEquals("Credit check approved.", decision.message());
    }

    @ParameterizedTest(name = "TC-05 score {0}, amount {1} is denied")
    @CsvSource({"300, 501", "450, 1000", "599, 500.01", "599, 501"})
    void bigAmountIsDeniedForLowScore(int score, double amount) {
        CreditDecision decision = service.checkCredit(account, score, amount);
        assertFalse(decision.approved());
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
                decision.message());
    }

    @Test // TC-06
    void creditCheckDoesNotChangeTheAccount() {
        service.checkCredit(account, 700, 800);
        assertEquals(1000, account.getBalance(), 0.001);
        assertEquals("Verified", account.getStatus());
    }

    // ---------- Cycle 3: the amount and the account status ----------

    @ParameterizedTest(name = "TC-07 amount {0} is invalid")
    @ValueSource(doubles = {0, -0.01, -500, Double.NaN, Double.POSITIVE_INFINITY})
    void invalidAmountThrows(double amount) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.checkCredit(account, 700, amount));
        assertEquals("Amount must be greater than 0.", error.getMessage());
    }

    @ParameterizedTest(name = "TC-08 {0} account is denied")
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void accountThatIsNotVerifiedIsDenied(String status) {
        account.setStatus(status);
        CreditDecision decision = service.checkCredit(account, 700, 100);
        assertFalse(decision.approved());
        assertEquals("Transaction denied: Account is not Verified.", decision.message());
    }

    // ---------- Cycle 4: the account status is checked before the score ----------

    @ParameterizedTest(name = "TC-09 {0} account with invalid score {1} is denied")
    @CsvSource({"Suspended, 299", "Suspended, 851", "Closed, 299", "Closed, 851"})
    void blockedAccountIsDeniedForAnyScore(String status, int score) {
        account.setStatus(status);
        CreditDecision decision = service.checkCredit(account, score, 100);
        assertFalse(decision.approved());
        assertEquals("Transaction denied: Account is not Verified.", decision.message());
    }
}
