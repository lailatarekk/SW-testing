package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SECTION B - WHITE-BOX tests for TransactionProcessor.validateTransactionMetrics()
 * (the TA's labelled "white-box testing target").
 *
 *   V1: status == Closed
 *   V2: amount <= 0
 *   V3: status == Suspended && amount > 100      (2 conditions)
 *   V4: creditScore < 600   && amount > 500      (2 conditions)
 *
 * Cyclomatic complexity, decision level : 4 + 1 = 5 basis paths
 * Cyclomatic complexity, condition level: 6 + 1 = 7 (= what JaCoCo reports)
 * Tests below: one per basis path + extra ones so each '&&' condition is
 * false on its own (short-circuit and non-short-circuit cases).
 */
@DisplayName("Section B - White-box: TransactionProcessor")
class TransactionProcessorWhiteBoxTest {

    private static boolean v(double amount, String status, int score) {
        return TransactionProcessor.validateTransactionMetrics(amount, 1000, status, score);
    }

    @Test @DisplayName("WB-P0 | implicit default constructor (class only has a static method)")
    void p0() { assertNotNull(new TransactionProcessor()); }

    @Test @DisplayName("WB-P1 | V1=T -> false")                                   void p1() { assertFalse(v(50, "Closed", 700)); }
    @Test @DisplayName("WB-P2 | V1=F, V2=T -> false")                             void p2() { assertFalse(v(0, "Verified", 700)); }
    @Test @DisplayName("WB-P3 | V2=F, V3=T (Suspended && >100) -> false")         void p3() { assertFalse(v(150, "Suspended", 700)); }
    @Test @DisplayName("WB-P4 | V3=F (short-circuit: not Suspended), V4=T -> false") void p4() { assertFalse(v(600, "Verified", 550)); }
    @Test @DisplayName("WB-P5 | V3=F, V4=F (short-circuit: score>=600) -> true")  void p5() { assertTrue(v(600, "Verified", 700)); }
    @Test @DisplayName("WB-P6 | V3=F via Suspended && amount<=100 -> continues")  void p6() { assertTrue(v(80, "Suspended", 700)); }
    @Test @DisplayName("WB-P7 | V4=F via score<600 && amount<=500 -> true")       void p7() { assertTrue(v(400, "Verified", 550)); }

    // Boundary of the constant 100 in V3. It exists only in the code, not in the spec, so it is a
    // white-box boundary. The 'true' results document what the code does; the spec forbids them (DEF-06).
    @Test @DisplayName("WB-P8 | V3 boundary: Suspended, 99.99 -> V3=F")   void p8()  { assertTrue(v(99.99, "Suspended", 700)); }
    @Test @DisplayName("WB-P9 | V3 boundary: Suspended, 100.00 -> V3=F")  void p9()  { assertTrue(v(100.00, "Suspended", 700)); }
    @Test @DisplayName("WB-P10 | V3 boundary: Suspended, 100.01 -> V3=T") void p10() { assertFalse(v(100.01, "Suspended", 700)); }
}
