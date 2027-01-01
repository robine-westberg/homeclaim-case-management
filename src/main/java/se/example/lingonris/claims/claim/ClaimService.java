package se.example.lingonris.claims.claim;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.example.lingonris.claims.audit.AuditService;
import se.example.lingonris.claims.audit.ClaimEventResponse;
import se.example.lingonris.claims.common.ResourceNotFoundException;
import se.example.lingonris.claims.policy.PolicyService;
import se.example.lingonris.claims.security.CurrentUser;
import se.example.lingonris.claims.security.Role;

@Service
@Transactional(readOnly = true)
class ClaimService {

    private static final ZoneId STOCKHOLM = ZoneId.of("Europe/Stockholm");

    private final ClaimRepository claims;
    private final PolicyService policies;
    private final AuditService audit;
    private final Clock clock;

    ClaimService(ClaimRepository claims, PolicyService policies, AuditService audit, Clock clock) {
        this.claims = claims;
        this.policies = policies;
        this.audit = audit;
        this.clock = clock;
    }

    List<ClaimResponse> list(CurrentUser user) {
        var visible = switch (user.role()) {
            case CUSTOMER -> claims.findByPolicyCustomerIdOrderByCreatedAtDesc(user.customerId());
            case HANDLER -> claims.findByHandlerIdOrderByCreatedAtDesc(user.id());
            case MANAGER -> claims.findAllByOrderByCreatedAtDesc();
        };
        return visible.stream().map(ClaimResponse::from).toList();
    }

    ClaimResponse get(Long id, CurrentUser user) {
        var claim = switch (user.role()) {
            case CUSTOMER -> claims.findByIdAndPolicyCustomerId(id, user.customerId());
            case HANDLER -> claims.findByIdAndHandlerId(id, user.id());
            case MANAGER -> claims.findById(id);
        };
        // Same answer for "missing" and "not yours", so existence is not revealed.
        return claim.map(ClaimResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Claim"));
    }

    @Transactional
    ClaimResponse create(CreateClaimRequest request, CurrentUser user) {
        if (user.role() != Role.CUSTOMER) {
            throw new AccessDeniedException("Only customers can report a claim");
        }
        var policy = policies.requireOwned(request.policyId(), user.customerId());
        var year = LocalDate.now(clock.withZone(STOCKHOLM)).getYear();
        var diaryNumber = "LF-%d-%06d".formatted(year, claims.nextDiarySequence());
        var claim = claims.save(new Claim(diaryNumber, policy, request.damageType(), request.damageDate(),
                request.description(), request.claimedAmount(), clock.instant()));
        audit.record(claim.getId(), user.id(), "CREATED", null, claim.getStatus().name());
        return ClaimResponse.from(claim);
    }

    List<ClaimEventResponse> events(Long id, CurrentUser user) {
        get(id, user); // same access rule as for the claim itself
        return audit.history(id);
    }

}