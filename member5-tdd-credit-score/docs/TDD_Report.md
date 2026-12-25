# IX. Test-Driven Development:

In this part we added a new feature, the **Client Credit Score Check**, and wrote its tests before its code. The check receives the account, the credit score and the requested amount, and it approves or denies the request. All **35 tests** pass, with 100% branch coverage of the new class.

## a. Requirements of the Feature:

CR1 to CR4 and CR6 come from the guidelines [2]. CR5, CR7 and the messages "Credit check approved." and "Transaction denied: Account is not Verified." are our own decisions. The guidelines list the account status as an input, and we read it from the `Account` object. The $1,000 transfer limit is not part of this check, because the guidelines give it to ClientController.

| ID | Requirement | Source |
|---|---|---|
| CR1 | A valid credit score is from 300 to 850. Any other score throws IllegalArgumentException with the message "Invalid credit score. Score must be between 300 and 850." | Document |
| CR2 | A request up to $500 is approved for any valid score. | Document |
| CR3 | A request above $500 is approved if the score is 600 or more. | Document |
| CR4 | A request above $500 with a score below 600 is denied with the message "Transaction denied: Credit score below 600 threshold for high-value requests." | Document |
| CR5 | The amount must be a number greater than 0. Any other amount throws IllegalArgumentException. | Team |
| CR6 | Only a Verified account can pass the check. Other accounts are denied first, whatever the score is. | Document |
| CR7 | The check never changes the balance or the status of the account. | Team |

## b. Test Plan:

| Item | Plan |
|---|---|
| Unit under test | bank.credit.CreditScoreService, method checkCredit |
| Approach | TDD: all the tests and a stub first (red), then the code in 3 small cycles (green), and a 4th cycle for a missed rule |
| Techniques | Equivalence partitioning, boundary value analysis, decision table |
| Tools | Java 17+ (run on JDK 23), JUnit 5.11.4, Maven, JaCoCo 0.8.13 |
| Entry criteria | Requirements CR1 to CR7 are written and the stub compiles |
| Exit criteria | All tests pass, 100% line and branch coverage of CreditScoreService |

The inputs were divided into these classes:

| Input | Class | Values tested |
|---|---|---|
| Score | Below 300 (invalid) | -1, 0, 299 |
| Score | 300 to 599 (low) | 300, 450, 599 |
| Score | 600 to 850 (good) | 600, 601, 700, 850 |
| Score | Above 850 (invalid) | 851, 1000 |
| Amount | 0 or less, or not a number (invalid) | 0, -0.01, -500, NaN, infinity |
| Amount | Up to 500 (small) | 0.01, 100, 250, 499.99, 500 |
| Amount | Above 500 (high) | 500.01, 501, 800, 1000, 5000 |

The decision table is for a valid amount:

| Rule | Verified? | Score valid? | Amount above 500? | Score 600 or more? | Result | Test |
|---|---|---|---|---|---|---|
| 1 | No | - | - | - | Denied | TC-08, TC-09 |
| 2 | Yes | No | - | - | Exception | TC-01, TC-02 |
| 3 | Yes | Yes | No | - | Approved | TC-03 |
| 4 | Yes | Yes | Yes | Yes | Approved | TC-04 |
| 5 | Yes | Yes | Yes | No | Denied | TC-05 |

## c. Test Cases:

The 9 test cases run as 35 tests, because most of them are repeated with several values. All of them pass. The account is Verified with a balance of 1000, unless the table says something else.

| TC | Cycle | Rule | Input (score, amount) | Expected | Runs |
|---|---|---|---|---|---|
| TC-01 | 1 | CR1 | Scores -1, 0, 299, 851, 1000 with amount 1000 | IllegalArgumentException with the exact message | 5 |
| TC-02 | 1 | CR1 | Scores 299, 851 with amount 100 | IllegalArgumentException | 2 |
| TC-03 | 2 | CR2 | (300, 0.01), (300, 500), (450, 250), (599, 499.99), (599, 500), (850, 500) | Approved | 6 |
| TC-04 | 2 | CR3 | (600, 500.01), (600, 501), (601, 501), (700, 5000), (850, 501) | Approved | 5 |
| TC-05 | 2 | CR4 | (300, 501), (450, 1000), (599, 500.01), (599, 501) | Denied with the exact message | 4 |
| TC-06 | 2 | CR7 | (700, 800) | Balance still 1000, status still Verified | 1 |
| TC-07 | 3 | CR5 | Score 700 with amounts 0, -0.01, -500, NaN, infinity | IllegalArgumentException | 5 |
| TC-08 | 3 | CR6 | Unverified, Suspended and Closed accounts, (700, 100) | Denied | 3 |
| TC-09 | 4 | CR6 | Suspended and Closed accounts, each with scores 299 and 851, amount 100 | Denied, no exception | 4 |

## d. TDD Cycles:

First we wrote the first 31 tests and a **stub**, which compiles but does nothing useful, so every test failed (red). Then we wrote the code in three small cycles until every test passed (green). When we checked the code against the guidelines again, we found that a Suspended or Closed account with an invalid score threw an exception, but it must be denied. So we added TC-09, saw it fail, and moved the status check to the top. The output of every run is saved in `docs/evidence`.

| Step | What was written | Passed | Failures + errors |
|---|---|---|---|
| Red | The first 31 tests and the stub, which throws UnsupportedOperationException | 0 / 31 | 12 + 19 |
| Cycle 1 | The score must be from 300 to 850 | 7 / 31 | 5 + 19 |
| Cycle 2 | The credit score rule for amounts above 500 | 23 / 31 | 8 + 0 |
| Cycle 3 (green) | The amount check and the Verified check | 31 / 31 | 0 |
| Cycle 4 (red) | TC-09, 4 new tests | 31 / 35 | 0 + 4 |
| Cycle 4 (green) | The Verified check moved to the top | 35 / 35 | 0 |

## e. Stub Code:

```java
public CreditDecision checkCredit(Account account, int score, double amount) {
    throw new UnsupportedOperationException("not done yet");
}
```

## f. Final Code:

This is the main method of `CreditScoreService`:

```java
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
```

## g. Coverage:

| Class | Instructions | Branches | Lines | Methods |
|---|---|---|---|---|
| CreditScoreService | 100% (56/56) | 100% (14/14) | 100% (10/10) | 100% (2/2) |
| CreditDecision | 100% (9/9) | n/a | 100% (1/1) | 100% (1/1) |
| Account | 24% | 0% | 44% | 67% |

The coverage of `Account` is low because this part uses only its status and balance. Its operations are tested in the other parts.

## h. TDD Summary:

Writing the tests first changed the design of the code:

- **The result has a message:** The tests had to know why a request was denied, so the method returns a `CreditDecision` (approved and message) in place of true or false.
- **The order of the checks:** TC-09 made us check the account status first, so a Suspended or Closed account is denied for any score. TC-02 made us check the score before the amount rule, so an invalid score is never approved, even for a small amount.
- **Simple rules make simple code:** Our first version had our own rating bands and credit limits. When the guidelines gave exact rules, we changed the tests first and then wrote the code again. The new code is one short method.

**Lesson:** Most mistakes are at the boundaries, such as 599 and 600 or 500 and 500.01. The value NaN is also dangerous, because the check `amount <= 0` does not stop it.
