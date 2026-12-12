package org.example;

public class TransactionProcessor {
    private static final String OWN_ACCOUNT_NUMBER = "123456789";
    private static final double MAX_TRANSFER_LIMIT = 1000.0;

    private final AccountService accountService;

    public TransactionProcessor(AccountService accountService) {
        this.accountService = accountService;
    }

    public String process(String transactionType, double amount) {
        return process(transactionType, amount, null);
    }

    public String process(String transactionType, double amount, String recipient) {
        if (transactionType == null || amount <= 0) {
            return "Invalid transaction type or amount.";
        }

        switch (transactionType.toLowerCase()) {
            case "deposit":
                if (accountService.deposit(amount)) {
                    return "Deposit successful.";
                }
                return "Deposit failed. Check account status.";

            case "withdraw":
                if (accountService.withdraw(amount)) {
                    return "Withdrawal successful.";
                }
                return "Withdrawal failed. Check account status or balance.";

            case "transfer":
                return processTransfer(amount, recipient);

            default:
                return "Unknown transaction type.";
        }
    }

    private String processTransfer(double amount, String recipient) {
        String to = (recipient == null) ? "" : recipient.trim();
        if (to.isEmpty()) {
            return "Please enter a recipient account number.";
        }
        if (!to.matches("\\d{9}")) {
            return "Recipient account number must be 9 digits.";
        }
        if (OWN_ACCOUNT_NUMBER.equals(to)) {
            return "Cannot transfer to the same account.";
        }
        if (amount > MAX_TRANSFER_LIMIT) {
            return "Transfer limit exceeded. Maximum per transfer is 1000.";
        }
        if (!accountService.withdraw(amount)) {
            return "Transfer limit exceeded. Maximum per transfer is 1000.";
        }
        return "Transfer successful.";
    }
}