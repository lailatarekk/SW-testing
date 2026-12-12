package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * STUB: stands in for TransactionProcessor, the module BELOW ClientController.
 *
 * It does no real work. It answers with a canned response and records every call it
 * receives, so a test can check what the controller passed down without involving the
 * processor, the service or the account.
 *
 * It extends the real class because the project has no interfaces to implement.
 */
public class TransactionProcessorStub extends TransactionProcessor {

    /** The message every call returns. Set it before the test runs. */
    public String response = "stub response";

    public final List<String> receivedTypes = new ArrayList<>();
    public final List<Double> receivedAmounts = new ArrayList<>();
    public final List<String> receivedRecipients = new ArrayList<>();

    public TransactionProcessorStub() {
        super(new AccountServiceStub());
    }

    @Override
    public String process(String transactionType, double amount) {
        return process(transactionType, amount, null);
    }

    @Override
    public String process(String transactionType, double amount, String recipient) {
        receivedTypes.add(transactionType);
        receivedAmounts.add(amount);
        receivedRecipients.add(recipient);
        return response;
    }

    public int callCount() {
        return receivedTypes.size();
    }
    //after doc
    public void reset() {
        receivedTypes.clear();
        receivedAmounts.clear();
        receivedRecipients.clear();
        response = "stub response";
    }
}
