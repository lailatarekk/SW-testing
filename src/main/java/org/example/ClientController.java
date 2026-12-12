package org.example;

public class ClientController {
    private final TransactionProcessor transactionProcessor;
    private final AccountService accountService;

    public ClientController(TransactionProcessor transactionProcessor,
                            AccountService accountService) {
        this.transactionProcessor = transactionProcessor;
        this.accountService = accountService;
    }

    public String handleTransaction(String type, String amountText) {
        return handleTransaction(type, amountText, null);
    }

    public String handleTransaction(String type, String amountText, String recipient) {
        if (amountText == null || amountText.trim().isEmpty()) {
            return "Please enter an amount.";
        }
        //fix no 2
        if (type != null && (type.equalsIgnoreCase("deposit") || type.equalsIgnoreCase("withdraw"))) {
            if (recipient == null || recipient.trim().isEmpty()) {
                return "Please enter an account number.";
            }
        }


        try {
            double amount = Double.parseDouble(amountText);
            //fix to deposit and withdraw integer amounts only
            if (!Double.isFinite(amount)) {
                return "Amount must be a valid number.";
            }
            if (amountText.trim().contains(".") || amount % 1 != 0) {
                return "Amount must be a whole number.";
            }
            if (amount < 1) {
                return "Amount must be at least 1 pound";
            }
            //
            return transactionProcessor.process(type, amount, recipient);
        } catch (NumberFormatException ex) {
            return "Amount must be a valid number.";
        }
    }

    public String getDashboardInfo() {
        return "Balance: " + accountService.getBalance()
                + " EGP | Status: " + accountService.getStatus();
    }
}