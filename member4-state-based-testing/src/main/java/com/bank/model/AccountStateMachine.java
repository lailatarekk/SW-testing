package com.bank.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Single source of truth for the account lifecycle.
 *
 * <pre>
 *  Unverified --Verify------> Verified
 *  Unverified --AdminAction-> Closed      (AdminReject in the guidelines)
 *  Verified   --Violation---> Suspended
 *  Suspended  --Appeal------> Verified
 *  Verified   --AdminAction-> Closed
 *  Suspended  --AdminAction-> Closed
 *  Closed     (final state, no outgoing transitions)
 * </pre>
 *
 * Every (state, event) pair that is not listed above is an illegal transition.
 */
public final class AccountStateMachine {

    private static final Map<AccountState, Map<AccountEvent, AccountState>> TRANSITIONS =
            new EnumMap<>(AccountState.class);

    private static final Map<AccountState, Set<Action>> ALLOWED_ACTIONS =
            new EnumMap<>(AccountState.class);

    static {
        for (AccountState s : AccountState.values()) {
            TRANSITIONS.put(s, new EnumMap<>(AccountEvent.class));
        }
        TRANSITIONS.get(AccountState.UNVERIFIED).put(AccountEvent.VERIFY, AccountState.VERIFIED);
        TRANSITIONS.get(AccountState.UNVERIFIED).put(AccountEvent.ADMIN_ACTION, AccountState.CLOSED);
        TRANSITIONS.get(AccountState.VERIFIED).put(AccountEvent.VIOLATION, AccountState.SUSPENDED);
        TRANSITIONS.get(AccountState.VERIFIED).put(AccountEvent.ADMIN_ACTION, AccountState.CLOSED);
        TRANSITIONS.get(AccountState.SUSPENDED).put(AccountEvent.APPEAL, AccountState.VERIFIED);
        TRANSITIONS.get(AccountState.SUSPENDED).put(AccountEvent.ADMIN_ACTION, AccountState.CLOSED);

        // State-dependent feature access (from the "State / Allowed / Illegal" table).
        ALLOWED_ACTIONS.put(AccountState.UNVERIFIED, EnumSet.of(Action.VIEW_STATEMENT));
        ALLOWED_ACTIONS.put(AccountState.VERIFIED, EnumSet.allOf(Action.class));
        // Suspended: Withdraw and Transfer are illegal. Deposit stays allowed,
        // matching the provided Account.deposit() which only blocks "Closed".
        ALLOWED_ACTIONS.put(AccountState.SUSPENDED, EnumSet.of(Action.DEPOSIT, Action.VIEW_STATEMENT));
        ALLOWED_ACTIONS.put(AccountState.CLOSED, EnumSet.of(Action.VIEW_STATEMENT));
    }

    private AccountStateMachine() {
    }

    /** @return the target state, or empty if the transition is illegal. */
    public static Optional<AccountState> next(AccountState from, AccountEvent event) {
        return Optional.ofNullable(TRANSITIONS.get(from).get(event));
    }

    public static boolean isLegal(AccountState from, AccountEvent event) {
        return next(from, event).isPresent();
    }

    public static boolean isAllowed(AccountState state, Action action) {
        return ALLOWED_ACTIONS.get(state).contains(action);
    }

    public static Set<Action> allowedActions(AccountState state) {
        return Collections.unmodifiableSet(ALLOWED_ACTIONS.get(state));
    }

    public static Set<AccountEvent> legalEvents(AccountState state) {
        return Collections.unmodifiableSet(TRANSITIONS.get(state).keySet());
    }
}
