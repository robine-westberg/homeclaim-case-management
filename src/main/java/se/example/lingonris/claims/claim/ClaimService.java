package se.example.lingonris.claims.claim;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.example.lingonris.claims.common.ResourceNotFoundException;
import se.example.lingonris.claims.security.CurrentUser;

@Service
@Transactional(readOnly = true)
class ClaimService {

    private final ClaimRepository claims;

    ClaimService(ClaimRepository claims) {
        this.claims = claims;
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

}