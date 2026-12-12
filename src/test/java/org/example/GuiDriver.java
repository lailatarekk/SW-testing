package org.example;

/**
 * DRIVER: plays the part of the GUI.
 *
 * In integration testing a driver replaces the module ABOVE the one under test.
 * ClientController is called by the GUI, so this class "clicks" the buttons by
 * calling the controller exactly the way the real screen would, and keeps what the
 * screen would show afterwards (notification box and dashboard text).
 *
 * It contains no assertions and no business logic. Tests decide what to check.
 */
public class GuiDriver {

    private final ClientController controller;
    private String notificationBox = "";
    private String accountNumberField = "";
    //after new Doc
    private int creditScoreField = 720;
    private String loginClientId = "";
    private String loginPassword = "";
    private String loginRole = "";


    public GuiDriver(ClientController controller) {
        this.controller = controller;
    }

    public void setAccountNumberField(String accountNumberField) {
        this.accountNumberField = accountNumberField;
    }

    // ---- user events (one per button on the dashboard) ----

    public String clickDeposit(String amountField) {
        notificationBox = controller.handleTransaction("deposit", amountField, accountNumberField);
        return notificationBox;
    }

    public String clickWithdraw(String amountField) {
        notificationBox = controller.handleTransaction("withdraw", amountField, accountNumberField);
        return notificationBox;
    }

    public String clickTransfer(String amountField) {
        return click("transfer", amountField);
    }

    public String clickTransfer(String recipientField, String amountField) {
        notificationBox = controller.handleTransaction("transfer", amountField, recipientField);
        return notificationBox;
    }

    /** For requests the screen has no button for (unknown, null or upper-case types). */
    public String clickButton(String transactionType, String amountField) {
        return click(transactionType, amountField);
    }

    /** The dashboard text the screen would display. */
    public String openDashboard() {
        return controller.getDashboardInfo();
    }

    /** What the notification box currently shows. */
    public String notificationBox() {
        return notificationBox;
    }
    //after new doc

    private String click(String transactionType, String amountField) {
        notificationBox = controller.handleTransaction(transactionType, amountField, accountNumberField);
        return notificationBox;
    }

    public void setCreditScoreField(int creditScoreField) {
        this.creditScoreField = creditScoreField;
    }

    public int getCreditScoreField() {
        return creditScoreField;
    }

    public void setLoginCredentials(String clientId, String password, String role) {
        this.loginClientId = clientId;
        this.loginPassword = password;
        this.loginRole = role;
    }

    // Optional helper if your controller exposes a credit-checked transaction overload:
    public String clickTransferWithCredit(String recipientField, String amountField, int score) {
        notificationBox = controller.handleTransaction("transfer", amountField, recipientField);
        return notificationBox;
    }
}