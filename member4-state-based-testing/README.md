# Member 4: State-Based Testing (Banking System)

Code under test: `BankingSystemCodePackage.java`, the file provided by the TA. It is copied to
`src/main/java/banking/` without any change. The expected results come from the state diagram.

Java 21, JUnit 5.10.2, Maven, JaCoCo 0.8.12.

| Test class | IDs | What it checks |
|---|---|---|
| `StateTransitionMatrixTest` | ST01-ST16 | Every state with every event |
| `StateOperationTest` | SA01-SA11 | Deposit, withdraw and transfer in each state |
| `StateScenarioTest` | SC01-SC12 | Longer paths through the state diagram |
| `StateMessageTest` | SM01-SM06 | The messages of ClientController in each state |
| `StateGuardConditionTest` | SG01-SG12 | Amount and receiver checks inside Verified |
| `StateDefectTest` | SD01-SD07 | Defects of the given code. These tests fail on purpose |

`ResultLogger` is a helper that prints one [PASS] or [FAIL] line for every test.

## Run

```
mvn clean test
```

57 tests, all pass. The coverage report is `target/site/jacoco/index.html`.

```
mvn test -Pdefects
```

7 tests, all fail, because each one shows a defect of the given code.

In IntelliJ, "Run All Tests" runs both groups together: 64 tests, 57 pass and 7 fail.
