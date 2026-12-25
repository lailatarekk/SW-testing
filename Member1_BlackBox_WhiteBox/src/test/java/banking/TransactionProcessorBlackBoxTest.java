package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SECTION A - BLACK-BOX tests for TransactionProcessor.validateTransactionMetrics(
 *     amount, balance, status, creditScore).
 * Spec used: guidelines section 4 / 7 (credit score rule: score < 600 AND amount > 500 -> reject)
 * and section 3 (Suspended = view only, Closed = everything blocked).
 * Expected values come from the SPEC, never from the code. The code's own "Suspended up to 100"
 * rule contradicts the spec: see DEF-06 (defect) and WB-P6, WB-P8..P10 (path/boundary of that branch).
 * Baseline for fields NOT under test: amount 50, balance 1000, Verified, score 700.
 */
@DisplayName("Section A - Black-box: TransactionProcessor")
class TransactionProcessorBlackBoxTest {

    private static boolean v(double amount, String status, int score) {
        return TransactionProcessor.validateTransactionMetrics(amount, 1000, status, score);
    }

    @ParameterizedTest(name = "{0}: status {1}, amount {2} -> {3}")
    @CsvSource({
        "BB-V01, Verified,  50,  true",
        "BB-V02, Closed,    50,  false",
        "BB-V03, Suspended, 150, false",
    })
    void statusPartitions(String id, String status, double amount, boolean expected) {
        assertEquals(expected, v(amount, status, 700), id);
    }

    @ParameterizedTest(name = "{0}: amount {1} -> {2}")
    @CsvSource({
        "BB-V04, -0.01, false",
        "BB-V05,  0.00, false",   // ON boundary
        "BB-V06,  0.01, true",
    })
    void amountAroundZero(String id, double amount, boolean expected) {
        assertEquals(expected, v(amount, "Verified", 700), id);
    }

    /** Just inside the valid score range 300..850 (outside values: DEF-07, DEF-08). */
    @ParameterizedTest(name = "{0}: score {1}, amount {2} -> {3}")
    @CsvSource({
        "BB-V07, 301, 500.01, false",
        "BB-V08, 849, 500.01, true",
        "BB-V09, 850, 500.01, true",
    })
    void scoreRangeEdges(String id, int score, double amount, boolean expected) {
        assertEquals(expected, v(amount, "Verified", score), id);
    }

    /** Two-variable BVA: credit score edge 600 x amount edge 500. */
    @ParameterizedTest(name = "{0}: score {1}, amount {2} -> {3}")
    @CsvSource({
        "BB-V10, 599, 500.00, true",    // low score but NOT high value
        "BB-V11, 599, 500.01, false",   // low score AND high value -> reject
        "BB-V12, 600, 500.01, true",    // ON score boundary -> approved
        "BB-V13, 601, 500.01, true",
        "BB-V14, 600, 1000,   true",
        "BB-V15, 300, 500.00, true",    // lowest valid score, low value
        "BB-V16, 300, 500.01, false",   // lowest valid score, high value
        "BB-V17, 850, 1000,   true",    // highest valid score
    })
    void creditScoreRule(String id, int score, double amount, boolean expected) {
        assertEquals(expected, v(amount, "Verified", score), id);
    }
}
