package se.example.lingonris.claims.audit;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "claim_event")
class ClaimEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long claimId;

    private Instant occurredAt;

    private String actorType;

    private Long actorUserId;

    private String eventType;

    private String fromStatus;

    private String toStatus;

    protected ClaimEvent() {
    }

    ClaimEvent(Long claimId, Instant occurredAt, Long actorUserId, String eventType, String fromStatus,
               String toStatus) {
        this.claimId = claimId;
        this.occurredAt = occurredAt;
        this.actorType = actorUserId == null ? "SYSTEM" : "USER";
        this.actorUserId = actorUserId;
        this.eventType = eventType;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
    }

    Instant getOccurredAt() {
        return occurredAt;
    }

    Long getActorUserId() {
        return actorUserId;
    }

    String getEventType() {
        return eventType;
    }

    String getFromStatus() {
        return fromStatus;
    }

    String getToStatus() {
        return toStatus;
    }

}