package se.example.lingonris.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ClaimStatusMachineTest {

    private static final Set<String> EXPECTED = Set.of(
            "RECEIVED>UNDER_REVIEW",
            "RECEIVED>WITHDRAWN",
            "UNDER_REVIEW>AWAITING_INFO",
            "UNDER_REVIEW>DECIDED_APPROVED",
            "UNDER_REVIEW>DECIDED_PARTIAL",
            "UNDER_REVIEW>DECIDED_REJECTED",
            "UNDER_REVIEW>WITHDRAWN",
            "AWAITING_INFO>UNDER_REVIEW",
            "AWAITING_INFO>CLOSED_NO_RESPONSE",
            "AWAITING_INFO>WITHDRAWN",
            "DECIDED_APPROVED>PAID",
            "DECIDED_APPROVED>RECONSIDERATION_REQUESTED",
            "DECIDED_PARTIAL>PAID",
            "DECIDED_PARTIAL>RECONSIDERATION_REQUESTED",
            "DECIDED_REJECTED>RECONSIDERATION_REQUESTED",
            "DECIDED_REJECTED>CLOSED",
            "RECONSIDERATION_REQUESTED>UNDER_REVIEW",
            "PAID>CLOSED",
            "PAID>RECONSIDERATION_REQUESTED");

    static Stream<Arguments> allPairs() {
        return Arrays.stream(ClaimStatus.values())
                .flatMap(from -> Arrays.stream(ClaimStatus.values())
                        .map(to -> Arguments.of(from, to)));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("allPairs")
    void onlyListedTransitionsAreAllowed(ClaimStatus from, ClaimStatus to) {
        assertThat(ClaimStatusMachine.isAllowed(from, to)).isEqualTo(EXPECTED.contains(from + ">" + to));
    }

    @Test
    void illegalTransitionIsExplained() {
        assertThatThrownBy(() -> ClaimStatusMachine.requireAllowed(ClaimStatus.CLOSED, ClaimStatus.PAID))
                .isInstanceOf(IllegalStatusTransitionException.class)
                .hasMessage("A claim in status CLOSED cannot change to PAID");
    }

}