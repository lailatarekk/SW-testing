package bank.credit;

// the answer of the credit check: approved or not, and the message for the client
public record CreditDecision(boolean approved, String message) {
}
