# Member 4: State-Based Testing (Banking System)

Java 21, JUnit 5.10, Maven, JaCoCo 0.8.12.

## Structure

```
src/main/java/com/bank/
  model/AccountState.java          4 states: Unverified, Verified, Suspended, Closed
  model/AccountEvent.java          4 events: Verify, Violation, Appeal, AdminAction
  model/Action.java                Deposit, Withdraw, Transfer, View Statement
  model/AccountStateMachine.java   transition table + allowed actions per state
  model/Account.java               state-aware account (deposit / withdraw / transfer)
  controller/AccountController.java GUI -> controller -> Account, button enabling, messages
  provided/Account.java            the original handout Account class (unchanged)
  ui/StateDashboard.java           Swing dashboard with a live state diagram
src/test/java/com/bank/statebased/
  StateTransitionMatrixTest.java   ST01-ST16  every state x event cell
  StateDependentActionTest.java    SA01-SA16  every state x action cell
  StateScenarioTest.java           SC01-SC12  paths through the diagram
  AccountControllerStateTest.java  SC13-SC22  buttons and messages per state
  StateGuardConditionTest.java     SG01-SG11  amount/target guards inside Verified
  ProvidedAccountStateDefectTest.java D01-D06 defects reproduced in the handout code
  ResultLogger.java                prints [PASS]/[FAIL] per test
```

## Run

From IntelliJ: open `pom.xml` as a project, then right-click `src/test/java` > Run 'All Tests'.

From a terminal (with Maven on PATH and JDK 21):

```
mvn clean test
```

The coverage report is written to `target/site/jacoco/index.html`.

To open the dashboard:

```
java -cp target/classes com.bank.ui.StateDashboard
```
