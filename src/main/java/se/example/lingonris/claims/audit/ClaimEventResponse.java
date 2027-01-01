package se.example.lingonris.claims.audit;

import java.time.Instant;

public record ClaimEventResponse(Instant occurredAt, String actor, String eventType, String fromStatus,
                                 String toStatus) {
}