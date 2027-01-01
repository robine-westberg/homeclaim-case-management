package se.example.lingonris.claims.claim;

import static se.example.lingonris.claims.claim.ClaimStatus.*;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Which status changes exist. Who may make them, and when, is decided by the services. */
final class ClaimStatusMachine {

    private static final Map<ClaimStatus, Set<ClaimStatus>> ALLOWED = new EnumMap<>(Map.ofEntries(
            Map.entry(RECEIVED, EnumSet.of(UNDER_REVIEW, WITHDRAWN)),
            Map.entry(UNDER_REVIEW, EnumSet.of(AWAITING_INFO, DECIDED_APPROVED, DECIDED_PARTIAL,
                    DECIDED_REJECTED, WITHDRAWN)),
            Map.entry(AWAITING_INFO, EnumSet.of(UNDER_REVIEW, CLOSED_NO_RESPONSE, WITHDRAWN)),
            Map.entry(DECIDED_APPROVED, EnumSet.of(PAID, RECONSIDERATION_REQUESTED)),
            Map.entry(DECIDED_PARTIAL, EnumSet.of(PAID, RECONSIDERATION_REQUESTED)),
            Map.entry(DECIDED_REJECTED, EnumSet.of(RECONSIDERATION_REQUESTED, CLOSED)),
            Map.entry(RECONSIDERATION_REQUESTED, EnumSet.of(UNDER_REVIEW)),
            // A paid decision can still be reconsidered within the time limit, see ADR 006.
            Map.entry(PAID, EnumSet.of(CLOSED, RECONSIDERATION_REQUESTED))));

    private ClaimStatusMachine() {
    }

    static boolean isAllowed(ClaimStatus from, ClaimStatus to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    static void requireAllowed(ClaimStatus from, ClaimStatus to) {
        if (!isAllowed(from, to)) {
            throw new IllegalStatusTransitionException(from, to);
        }
    }

}