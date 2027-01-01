package se.example.lingonris.claims.audit;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import se.example.lingonris.claims.security.ActorLabelService;

@Service
public class AuditService {

    private final ClaimEventRepository events;
    private final ActorLabelService actors;
    private final Clock clock;

    AuditService(ClaimEventRepository events, ActorLabelService actors, Clock clock) {
        this.events = events;
        this.actors = actors;
        this.clock = clock;
    }

    /** Must run in the caller's transaction, so a change is never saved without its log row. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(Long claimId, Long actorUserId, String eventType, String fromStatus, String toStatus) {
        events.save(new ClaimEvent(claimId, clock.instant(), actorUserId, eventType, fromStatus, toStatus));
    }

    @Transactional(readOnly = true)
    public List<ClaimEventResponse> history(Long claimId) {
        var history = events.findByClaimIdOrderByOccurredAtAscIdAsc(claimId);
        var labels = actors.labelsFor(history.stream()
                .map(ClaimEvent::getActorUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList());
        return history.stream()
                .map(event -> new ClaimEventResponse(event.getOccurredAt(),
                        event.getActorUserId() == null ? "SYSTEM" : labels.get(event.getActorUserId()),
                        event.getEventType(), event.getFromStatus(), event.getToStatus()))
                .toList();
    }

}