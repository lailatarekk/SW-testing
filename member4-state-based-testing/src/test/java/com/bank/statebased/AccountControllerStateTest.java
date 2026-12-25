package com.bank.statebased;

import com.bank.controller.AccountController;
import com.bank.model.Account;
import com.bank.model.AccountEvent;
import com.bank.model.AccountState;
import com.bank.model.Action;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * State-dependent behaviour as the dashboard sees it: which buttons are enabled
 * in each state and which message appears in the notification box.
 */
@DisplayName("Controller: state-dependent buttons and messages")
@ExtendWith(ResultLogger.class)
class AccountControllerStateTest {

    @ParameterizedTest(name = "{0}: buttons in {1} -> Deposit={2} Withdraw={3} Transfer={4} Statement={5}")
    @CsvSource({
            "SC13, UNVERIFIED, false, false, false, true",
            "SC14, VERIFIED,   true,  true,  true,  true",
            "SC15, SUSPENDED,  true,  false, false, true",
            "SC16, CLOSED,     false, false, false, true"
    })
    void buttonsEnabledPerState(String id, AccountState state, boolean deposit, boolean withdraw,
                                boolean transfer, boolean statement) {
        AccountController c = new AccountController(new Account("123456789", "John Doe", 1000.0, state));

        assertEquals(deposit, c.isButtonEnabled(Action.DEPOSIT), id + " Deposit");
        assertEquals(withdraw, c.isButtonEnabled(Action.WITHDRAW), id + " Withdraw");
        assertEquals(transfer, c.isButtonEnabled(Action.TRANSFER), id + " Transfer");
        assertEquals(statement, c.isButtonEnabled(Action.VIEW_STATEMENT), id + " View Statement");
    }

    @ParameterizedTest(name = "{0}: admin event buttons in {1} -> Verify={2} Violation={3} Appeal={4} AdminAction={5}")
    @CsvSource({
            "SC17, UNVERIFIED, true,  false, false, true",
            "SC18, VERIFIED,   false, true,  false, true",
            "SC19, SUSPENDED,  false, false, true,  true",
            "SC20, CLOSED,     false, false, false, false"
    })
    void eventButtonsEnabledPerState(String id, AccountState state, boolean verify, boolean violation,
                                     boolean appeal, boolean admin) {
        AccountController c = new AccountController(new Account("123456789", "John Doe", 1000.0, state));

        assertEquals(verify, c.isEventEnabled(AccountEvent.VERIFY), id);
        assertEquals(violation, c.isEventEnabled(AccountEvent.VIOLATION), id);
        assertEquals(appeal, c.isEventEnabled(AccountEvent.APPEAL), id);
        assertEquals(admin, c.isEventEnabled(AccountEvent.ADMIN_ACTION), id);
    }

    @Test
    @DisplayName("SC21: notification messages follow the state (Verified -> Suspended -> Closed)")
    void messagesFollowState() {
        AccountController c = new AccountController(new Account("123456789", "John Doe", 1000.0, AccountState.VERIFIED));

        assertEquals("Deposit successful", c.deposit(100));
        assertEquals("Violation: Verified -> Suspended", c.fire(AccountEvent.VIOLATION));
        assertEquals("Withdraw not allowed: account is Suspended", c.withdraw(50));
        assertEquals("Transfer not allowed: account is Suspended", c.transfer(null, 50));
        assertEquals("AdminAction: Suspended -> Closed", c.fire(AccountEvent.ADMIN_ACTION));
        assertEquals("Deposit not allowed: account is Closed", c.deposit(100));
        assertEquals(1100.0, c.getAccount().getBalance(), 0.001);
    }

    @Test
    @DisplayName("SC22: illegal transition request shows an error message and keeps the state")
    void illegalTransitionMessage() {
        AccountController c = new AccountController(new Account("123456789", "John Doe", 1000.0, AccountState.CLOSED));

        assertEquals("Illegal transition: Appeal is not allowed when Closed", c.fire(AccountEvent.APPEAL));
        assertEquals(AccountState.CLOSED, c.getAccount().getState());
    }
}
