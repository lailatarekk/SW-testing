package bank.credit;

import bank.account.Account;

// checks if a client can take the amount they ask for
public class CreditScoreService {
    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 850;
    private static final int GOOD_SCORE = 600;     // needed for high amounts
    private static final double HIGH_AMOUNT = 500; // up to this amount any valid score is enough

    public CreditDecision checkCredit(Account account, int score, double amount) {
        // only verified accounts are allowed, whatever the score is
        if (!account.getStatus().equals("Verified")) {
            return new CreditDecision(false, "Transaction denied: Account is not Verified.");
        }

        // the score must be in the valid range
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }

        // the amount must be a real number above 0 (isFinite stops NaN)
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }

        // a high amount needs a good score
        if (amount > HIGH_AMOUNT && score < GOOD_SCORE) {
            return new CreditDecision(false,
                    "Transaction denied: Credit score below 600 threshold for high-value requests.");
        }

        return new CreditDecision(true, "Credit check approved.");
    }
}
