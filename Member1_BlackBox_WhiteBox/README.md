# Banking System – Member 1: Black-Box + White-Box Testing

Code under test: **`BankingSystemCodePackage.java` provided by the TA**, copied unchanged to
`src/main/java/banking/`. All tests live in package `banking` (the classes are package-private).

## What's here
```
src/main/java/banking/BankingSystemCodePackage.java   TA's code (unchanged)
src/test/java/banking/
  AccountBlackBoxTest.java               Section A – EP + BVA: deposit, withdraw, transfer
  TransactionProcessorBlackBoxTest.java  Section A – EP + BVA: validateTransactionMetrics (credit score rule)
  ServiceAndControllerBlackBoxTest.java  Section A – messages seen by the GUI (controller -> service -> account)
  AccountWhiteBoxTest.java               Section B – CFG paths for deposit/withdraw/transfer/updateStatus
  TransactionProcessorWhiteBoxTest.java  Section B – basis paths of the TA's "white-box target"
  AccountServiceWhiteBoxTest.java        Section B – findAccount loop (0 / 1 / many) + controller branches
  SpecDefectTest.java                    10 defects found (tagged "defect", expected to FAIL)
reports/
  test-results.txt          114 tests, 114 passed
  coverage-summary.txt      per-method line/branch coverage (text export)
  coverage-html/index.html  JaCoCo HTML report – open in a browser
  coverage.csv
  defects/test-results.txt  the 10 failing spec-defect tests
BlackAndWhiteBoxReport.pdf  report section: graphs, full test tables, coverage, bugs
cfg/                        the control flow graphs as images
TEST_CASES.md               all test case tables (inputs, expected, actual)
```

## How to run
* **IntelliJ / Eclipse:** open this folder as a Maven project → right-click `src/test/java` → *Run with Coverage*.
* **Command line:** `mvn test` → coverage report at `target/site/jacoco/index.html`
* **Show the defects:** `mvn test -Pdefects` (these 10 tests fail on purpose – they prove the bugs).

## Results
| Metric | Result |
|---|---|
| Tests | 114 run, 114 passed |
| Line coverage | 81/81 = 100% |
| Branch coverage | 67/67 = 100% |
| Defects found | 10 (see TEST_CASES.md §6) |
