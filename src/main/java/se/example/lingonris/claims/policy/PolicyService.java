package se.example.lingonris.claims.policy;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.example.lingonris.claims.common.ResourceNotFoundException;
import se.example.lingonris.claims.security.CurrentUser;
import se.example.lingonris.claims.security.Role;

@Service
@Transactional(readOnly = true)
public class PolicyService {

    private final PolicyRepository policies;

    PolicyService(PolicyRepository policies) {
        this.policies = policies;
    }

    List<PolicyResponse> list(CurrentUser user) {
        requireCustomer(user);
        return policies.findByCustomerIdOrderByPolicyNumber(user.customerId()).stream()
                .map(PolicyResponse::from)
                .toList();
    }

    PolicyResponse get(Long id, CurrentUser user) {
        requireCustomer(user);
        return policies.findByIdAndCustomerId(id, user.customerId())
                .map(PolicyResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Policy"));
    }

    private static void requireCustomer(CurrentUser user) {
        if (user.role() != Role.CUSTOMER) {
            throw new AccessDeniedException("Only customers can read policies");
        }
    }

    public Policy requireOwned(Long policyId, Long customerId) {
        return policies.findByIdAndCustomerId(policyId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy"));
    }

}