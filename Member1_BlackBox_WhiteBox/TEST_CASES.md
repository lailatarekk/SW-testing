# Member 1 – Test Case Document (Black-Box + White-Box)

Banking System Term Project · CSE341 / CSE338 / CSE225 · Fall 2026
Code under test: `BankingSystemCodePackage.java` (TA version, unchanged).
All results come from the actual run in `reports/test-results.txt` (114/114 passed).

---

## 1. Equivalence Partitioning tables

### 1.1 Account.deposit(amount)
| Class | Condition | Type | Representative | Test ID | Actual |
|---|---|---|---|---|---|
| EP1 | amount > 0, Verified | Valid | 200 | BB-D01 | true, bal 1200 |
| EP2 | amount < 0 | Invalid | -100 | BB-D02 (= PDF BB01) | false |
| EP3 | amount = 0 | Invalid | 0 | BB-D03 | false |
| EP4 | status Closed | Invalid | 200 | BB-D04 | false |
| EP5 | status Suspended | Valid (only withdraw/transfer locked) | 200 | BB-D05 | true |
| EP6 | status Unverified | Invalid (spec) | 100 | DEF-03 | **true ❌** |
| EP7 | amount NaN | Invalid | NaN | DEF-10 | **true ❌** |

### 1.2 Account.withdraw(amount)
| Class | Condition | Type | Representative | Test ID | Actual |
|---|---|---|---|---|---|
| EP1 | 0 < amount ≤ balance, Verified | Valid | 50 (bal 1000) | BB-W01 (= PDF BB02) | true |
| EP2 | amount > balance | Invalid | 500 (bal 100) | BB-W02 (= PDF BB03) | false |
| EP3 | Suspended | Invalid | 50 | BB-W03 | false |
| EP4 | Closed | Invalid | 50 | BB-W04 | false |
| EP5 | amount < 0 | Invalid | -50 | BB-W05 | false |
| EP6 | amount = 0 | Invalid | 0 | BB-W06 | false |
| EP7 | Unverified | Invalid (spec) | 10 | DEF-04 | **true ❌** |

### 1.3 Account.transfer(target, amount, limit = 1000)
| Class | Condition | Type | Test ID |
|---|---|---|---|
| EP1 | 0 < amount ≤ 1000, ≤ balance, both Verified | Valid | BB-T04, BB-T12 |
| EP2 | amount ≤ 0 | Invalid | BB-T01, T02 |
| EP3 | amount > limit | Invalid | BB-T07, T08 |
| EP4 | amount > balance | Invalid | BB-T11 |
| EP5 | sender Suspended / Closed | Invalid | BB-T13, T14 |
| EP6 | receiver Closed / null | Invalid | BB-T15, T17 |
| EP7 | receiver Suspended | Valid | BB-T16 |
| EP8 | sender Unverified | Invalid (spec) | DEF-05 ❌ |
| EP9 | daily total > 1000 | Invalid (spec) | DEF-02 ❌ |

### 1.4 TransactionProcessor.validateTransactionMetrics(amount, balance, status, creditScore)
| Variable | Valid classes | Invalid classes |
|---|---|---|
| status | Verified (BB-V01) | Closed (BB-V02), Suspended (BB-V03; any amount per spec, code allows ≤ 100: DEF-06 ❌) |
| amount | > 0 (BB-V06) | ≤ 0 (BB-V04, V05) |
| score × amount | score ≥ 600 any amount (BB-V12–V14, V17); score < 600 with amount ≤ 500 (BB-V10, V15) | score < 600 with amount > 500 (BB-V11, V16) |
| score range | 300 … 850 | < 300 or > 850 should throw (DEF-07, DEF-08 ❌) |

### 1.5 ClientController (through AccountService)
| Action | Valid | Invalid |
|---|---|---|
| handleDeposit | known account, amount > 0 (BB-C01) | negative (C02), closed (C03), unknown account (C04) |
| handleWithdrawal | known Verified, ≤ balance (C05) | overdraft (C06), suspended (C07), unknown (C08) |
| handleTransfer | both found and valid (C09) | receiver closed (C10), sender suspended (C11), > limit (C12), unknown source/target (C13, C14) |

---

## 2. Boundary Value Analysis tables

| Variable | Boundary | Below | On | Above | Test IDs |
|---|---|---|---|---|---|
| deposit amount | 0 | -0.01 → false | 0 → false | 0.01 → true | BB-D06, D07, D08 |
| withdraw amount | 0 | -0.01 → false | (0 → false, BB-W06) | 0.01 → true | BB-W07, W08 |
| withdraw amount (bal 500) | balance | 499.99 → true | 500 → true | 500.01 → false | BB-W09, W10, W11 |
| transfer amount | 0 | -0.01 → false | 0 → false | 0.01 → true | BB-T01, T02, T03 |
| transfer amount | limit 1000 | 999.99 → true | 1000 → true | 1000.01 → false | BB-T05, T06, T07 |
| transfer amount (bal 300) | balance | 299.99 → true | 300 → true | 300.01 → false | BB-T09, T10, T11 |
| metrics amount | 0 | -0.01 → false | 0 → false | 0.01 → true | BB-V04, V05, V06 |
| credit score (amount 500.01) | 600 | 599 → false | 600 → true | 601 → true | BB-V11, V12, V13 |
| amount (score 599) | 500 | – | 500.00 → true | 500.01 → false | BB-V10, V11 |
| credit score range | 300 / 850 | 299 → should throw ❌ | 300 / 850 → valid (301, 849 too) | 851 → should throw ❌ | DEF-07, BB-V15/V07, BB-V08/V09, DEF-08 |

---

## 3. Black-box test cases (all)

### 3.1 deposit
| ID | Precondition | Input | Expected | Actual | Balance after | Covers | Result |
|---|---|---|---|---|---|---|---|
| BB-D01 | 1000, Verified | deposit(200) | true | true | 1200 | EP: valid amount | Pass |
| BB-D02 | 1000, Verified | deposit(-100) | false | false | 1000 | EP: negative (PDF BB01) | Pass |
| BB-D03 | 1000, Verified | deposit(0) | false | false | 1000 | EP: zero | Pass |
| BB-D04 | 1000, Closed | deposit(200) | false | false | 1000 | EP: Closed | Pass |
| BB-D05 | 1000, Suspended | deposit(200) | true | true | 1200 | EP: Suspended (assumption A1) | Pass |
| BB-D06 | 1000, Verified | deposit(-0.01) | false | false | 1000 | BVA: below 0 | Pass |
| BB-D07 | 1000, Verified | deposit(0) | false | false | 1000 | BVA: on 0 | Pass |
| BB-D08 | 1000, Verified | deposit(0.01) | true | true | 1000.01 | BVA: above 0 | Pass |
| BB-D09 | 1000, Verified | deposit(1000000) | true | true | 1001000 | Large value | Pass |

### 3.2 withdraw
| ID | Precondition | Input | Expected | Actual | Balance after | Covers | Result |
|---|---|---|---|---|---|---|---|
| BB-W01 | 1000, Verified | withdraw(50) | true | true | 950 | EP: valid (PDF BB02) | Pass |
| BB-W02 | 100, Verified | withdraw(500) | false | false | 100 | EP: overdraft (PDF BB03) | Pass |
| BB-W03 | 1000, Suspended | withdraw(50) | false | false | 1000 | EP: Suspended | Pass |
| BB-W04 | 1000, Closed | withdraw(50) | false | false | 1000 | EP: Closed | Pass |
| BB-W05 | 1000, Verified | withdraw(-50) | false | false | 1000 | EP: negative | Pass |
| BB-W06 | 1000, Verified | withdraw(0) | false | false | 1000 | EP: zero / BVA: on 0 | Pass |
| BB-W07 | 500, Verified | withdraw(-0.01) | false | false | 500 | BVA: below 0 | Pass |
| BB-W08 | 500, Verified | withdraw(0.01) | true | true | 499.99 | BVA: above 0 | Pass |
| BB-W09 | 500, Verified | withdraw(499.99) | true | true | 0.01 | BVA: below balance | Pass |
| BB-W10 | 500, Verified | withdraw(500) | true | true | 0 | BVA: equal to balance | Pass |
| BB-W11 | 500, Verified | withdraw(500.01) | false | false | 500 | BVA: above balance | Pass |
| BB-W12 | 0, Verified | withdraw(0.01) | false | false | 0 | BVA: empty account | Pass |

### 3.3 transfer (receiver starts at 0, limit 1000)
| ID | Precondition | Input | Expected | Actual | Balance after | Covers | Result |
|---|---|---|---|---|---|---|---|
| BB-T01 | 5000, Verified to Verified | transfer(-0.01) | false | false | 5000 / 0 | BVA: below 0 | Pass |
| BB-T02 | 5000, Verified to Verified | transfer(0) | false | false | 5000 / 0 | BVA: on 0 | Pass |
| BB-T03 | 5000, Verified to Verified | transfer(0.01) | true | true | 4999.99 / 0.01 | BVA: above 0 | Pass |
| BB-T04 | 5000, Verified to Verified | transfer(500) | true | true | 4500 / 500 | EP: valid | Pass |
| BB-T05 | 5000, Verified to Verified | transfer(999.99) | true | true | 4000.01 / 999.99 | BVA: below limit | Pass |
| BB-T06 | 5000, Verified to Verified | transfer(1000) | true | true | 4000 / 1000 | BVA: on limit | Pass |
| BB-T07 | 5000, Verified to Verified | transfer(1000.01) | false | false | 5000 / 0 | BVA: above limit | Pass |
| BB-T08 | 5000, Verified to Verified | transfer(5000) | false | false | 5000 / 0 | EP: far above limit | Pass |
| BB-T09 | 300, Verified to Verified | transfer(299.99) | true | true | 0.01 / 299.99 | BVA: below balance | Pass |
| BB-T10 | 300, Verified to Verified | transfer(300) | true | true | 0 / 300 | BVA: equal to balance | Pass |
| BB-T11 | 300, Verified to Verified | transfer(300.01) | false | false | 300 / 0 | BVA: above balance | Pass |
| BB-T12 | 1000, Verified to Verified | transfer(100) | true | true | 900 / 100 | EP: both Verified | Pass |
| BB-T13 | 1000, Suspended to Verified | transfer(100) | false | false | 1000 / 0 | EP: sender Suspended | Pass |
| BB-T14 | 1000, Closed to Verified | transfer(100) | false | false | 1000 / 0 | EP: sender Closed | Pass |
| BB-T15 | 1000, Verified to Closed | transfer(100) | false | false | 1000 / 0 | EP: receiver Closed | Pass |
| BB-T16 | 1000, Verified to Suspended | transfer(100) | true | true | 900 / 100 | EP: receiver Suspended (A1) | Pass |
| BB-T17 | 1000, Verified to null | transfer(100) | false | false | 1000 / - | EP: no receiver | Pass |

### 3.4 validateTransactionMetrics (balance 1000)
| ID | Precondition | Input | Expected | Actual | Balance after | Covers | Result |
|---|---|---|---|---|---|---|---|
| BB-V01 | Verified, score 700 | amount 50 | true | true | - | EP: Verified | Pass |
| BB-V02 | Closed, score 700 | amount 50 | false | false | - | EP: Closed | Pass |
| BB-V03 | Suspended, score 700 | amount 150 | false | false | - | EP: Suspended | Pass |
| BB-V04 | Verified, score 700 | amount -0.01 | false | false | - | BVA: below 0 | Pass |
| BB-V05 | Verified, score 700 | amount 0 | false | false | - | BVA: on 0 | Pass |
| BB-V06 | Verified, score 700 | amount 0.01 | true | true | - | BVA: above 0 | Pass |
| BB-V07 | Verified, score 301 | amount 500.01 | false | false | - | BVA: score range, just inside 300 | Pass |
| BB-V08 | Verified, score 849 | amount 500.01 | true | true | - | BVA: score range, just inside 850 | Pass |
| BB-V09 | Verified, score 850 | amount 500.01 | true | true | - | BVA: score range, on 850 | Pass |
| BB-V10 | Verified, score 599 | amount 500 | true | true | - | BVA: low score, amount on 500 | Pass |
| BB-V11 | Verified, score 599 | amount 500.01 | false | false | - | BVA: score below 600 | Pass |
| BB-V12 | Verified, score 600 | amount 500.01 | true | true | - | BVA: score on 600 | Pass |
| BB-V13 | Verified, score 601 | amount 500.01 | true | true | - | BVA: score above 600 | Pass |
| BB-V14 | Verified, score 600 | amount 1000 | true | true | - | EP: good score, high value | Pass |
| BB-V15 | Verified, score 300 | amount 500 | true | true | - | BVA: score on 300, low value | Pass |
| BB-V16 | Verified, score 300 | amount 500.01 | false | false | - | BVA: score on 300, high value | Pass |
| BB-V17 | Verified, score 850 | amount 1000 | true | true | - | EP: best score, high value | Pass |

### 3.5 ClientController messages
| ID | Precondition | Input | Expected | Actual | Balance after | Covers | Result |
|---|---|---|---|---|---|---|---|
| BB-C01 | ACC-1001 | handleDeposit(200) | Deposit successful | Deposit successful | - | Valid | Pass |
| BB-C02 | ACC-1001 | handleDeposit(-5) | Deposit failed: Invalid amount or account closed | Deposit failed: Invalid amount or account closed | - | Negative | Pass |
| BB-C03 | ACC-3003 | handleDeposit(200) | Deposit failed: Invalid amount or account closed | Deposit failed: Invalid amount or account closed | - | Closed | Pass |
| BB-C04 | ACC-9999 | handleDeposit(200) | Deposit failed: Invalid amount or account closed | Deposit failed: Invalid amount or account closed | - | Unknown account | Pass |
| BB-C05 | ACC-1001 | handleWithdrawal(200) | Withdrawal successful | Withdrawal successful | - | Valid | Pass |
| BB-C06 | ACC-1001 | handleWithdrawal(1001) | Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount | Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount | - | Overdraft | Pass |
| BB-C07 | ACC-2002 | handleWithdrawal(10) | Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount | Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount | - | Suspended | Pass |
| BB-C08 | ACC-9999 | handleWithdrawal(10) | Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount | Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount | - | Unknown account | Pass |
| BB-C09 | ACC-1001 to ACC-4004 | handleTransfer(300) | Transfer successful | Transfer successful | - | Valid | Pass |
| BB-C10 | ACC-1001 to ACC-3003 | handleTransfer(100) | Transfer failed: Check status, balance, or transfer limit | Transfer failed: Check status, balance, or transfer limit ($1000.0) | - | Receiver Closed | Pass |
| BB-C11 | ACC-2002 to ACC-1001 | handleTransfer(100) | Transfer failed: Check status, balance, or transfer limit | Transfer failed: Check status, balance, or transfer limit ($1000.0) | - | Sender Suspended | Pass |
| BB-C12 | ACC-1001 to ACC-2002 | handleTransfer(1000.01) | Transfer failed: Check status, balance, or transfer limit | Transfer failed: Check status, balance, or transfer limit ($1000.0) | - | Above limit | Pass |
| BB-C13 | ACC-9999 to ACC-1001 | handleTransfer(10) | Transfer failed: Account not found | Transfer failed: Account not found | - | Unknown sender | Pass |
| BB-C14 | ACC-1001 to ACC-9999 | handleTransfer(10) | Transfer failed: Account not found | Transfer failed: Account not found | - | Unknown receiver | Pass |

BB-S01 runs deposit 50 → withdraw 30 → transfer 120 → withdraw 1 on a balance of 100: true, true, true, false. Pass.

---

## 4. White-box test cases (with coverage annotations)

### 4.1 Account
| ID | Decision / condition outcome | Covers |
|---|---|---|
| WB-D1 / D2 / D3 | D1 true via Closed · true via amount≤0 · false | deposit 100% branch + condition |
| WB-W1 / W2 / W3 | W1 true via Closed · via Suspended · via amount≤0 | each of the 3 conditions |
| WB-W4 / W5 | W2 true (overdraft) · W2 false (success) | withdraw 100% |
| WB-T1 / T2 | T1 true via Closed · via Suspended | |
| WB-T3 / T4 / T5 | T2 true via amount≤0 · >limit · >balance | each of the 3 conditions |
| WB-T6 / T7 | T3 true via null · via target Closed | |
| WB-T8 | T1, T2, T3 all false → money moves | transfer 100% |
| WB-U1 … U8 | every switch case, each inner `if` true and false, default | updateStatus 100% |

### 4.2 TransactionProcessor.validateTransactionMetrics
| ID | Path | Result |
|---|---|---|
| WB-P1 | V1 = T | false |
| WB-P2 | V1 = F → V2 = T | false |
| WB-P3 | V2 = F → V3 = T (Suspended && >100) | false |
| WB-P4 | V3 = F (not Suspended) → V4 = T | false |
| WB-P5 | V3 = F → V4 = F (score ≥ 600) | true |
| WB-P6 | V3 = F via Suspended but amount ≤ 100 | true |
| WB-P7 | V4 = F via score < 600 but amount ≤ 500 | true |

V(G) decision level = 4 + 1 = **5**; condition level = 6 + 1 = **7** (JaCoCo complexity 7). 7 path tests, 3 boundary tests on the code's own $100 constant (WB-P8, P9, P10) + WB-P0 (constructor).
WB-P6, P8 and P9 return true because the code does that; the spec forbids it (DEF-06). Control flow graphs: `BlackAndWhiteBoxReport.pdf`, section 3, and `cfg/`.

### 4.3 AccountService.findAccount loop
| ID | Iterations | Exit |
|---|---|---|
| WB-F0 | 0 | return null |
| WB-F1 | 1 | found |
| WB-F2 | 1 | return null |
| WB-F3 | 3 (many) | found on last |
| WB-F4 | many | return null |

### 4.4 Coverage achieved (JaCoCo 0.8.12)
| Class | Method | Lines | Branches | Complexity |
|---|---|---|---|---|
| Account | deposit | 4/4 | 4/4 | 3 |
| Account | withdraw | 6/6 | 8/8 | 5 |
| Account | transfer | 9/9 | 14/14 | 8 |
| Account | updateStatus | 7/7 | 11/11 | 8 |
| AccountService | findAccount | 5/5 | 4/4 | 3 |
| AccountService | processDeposit / processWithdrawal | 3/3 · 3/3 | 2/2 · 2/2 | 2 · 2 |
| TransactionProcessor | validateTransactionMetrics | 9/9 | 12/12 | 7 |
| ClientController | handleDeposit / handleWithdrawal / handleTransfer | 4/4 · 4/4 · 8/8 | 2/2 · 2/2 · 6/6 | 2 · 2 · 4 |
| **Total** | | **81/81 = 100%** | **67/67 = 100%** | |

---

## 5. Differences from the earlier PDF version of Account
The TA's version adds `amount <= 0` to `withdraw()` — the PDF version accepted `withdraw(-50)` and *added* money. That bug is fixed in this code; tests BB-W05, BB-W06, BB-W07 and WB-W3 confirm the fix.

---

## 6. Defects found (spec vs TA code) — `mvn test -Pdefects`

| ID | Input | Spec says | Code does | Severity |
|---|---|---|---|---|
| DEF-01 | transfer 1500 via controller | message "…limit ($1,000.00)" | prints "…limit ($1000.0)" | Low (UI text) |
| DEF-02 | two transfers of 600 on the same day | $1,000 limit **per day** | both succeed (only per-transaction check) | High |
| DEF-03 | deposit(100) on Unverified | rejected | accepted | High |
| DEF-04 | withdraw(10) on Unverified | rejected | accepted | High |
| DEF-05 | transfer from Unverified | rejected | accepted | High |
| DEF-06 | validateTransactionMetrics(50, Suspended) | Suspended = transfers/withdrawals locked | returns true for amounts ≤ 100 | Medium |
| DEF-07 | creditScore 299 | throw IllegalArgumentException | returns normally | Medium |
| DEF-08 | creditScore 851 | throw IllegalArgumentException | returns normally | Medium |
| DEF-09 | amount 900, balance 100 | reject (more than balance) | `balance` parameter never used → true | Medium (found by white-box: unused parameter) |
| DEF-10 | deposit(NaN) | reject | accepted, balance becomes NaN | Medium |

Suggested fixes (not applied, so the whole team tests the same baseline):
```java
// Account: allow money operations only in Verified (deposit also in Suspended)
if (!status.equals("Verified") && !status.equals("Suspended")) return false;   // deposit
if (!status.equals("Verified")) return false;                                   // withdraw / transfer
if (!(amount > 0)) return false;   // also rejects NaN

// TransactionProcessor
if (creditScore < 300 || creditScore > 850)
    throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
if (amount > balance) return false;

// ClientController
String.format("($%,.2f)", dailyTransferLimit)   // -> ($1,000.00)
```
