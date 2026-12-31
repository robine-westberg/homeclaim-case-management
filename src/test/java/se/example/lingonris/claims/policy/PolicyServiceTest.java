package se.example.lingonris.claims.policy;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import se.example.lingonris.claims.common.ResourceNotFoundException;
import se.example.lingonris.claims.security.CurrentUser;
import se.example.lingonris.claims.security.Role;

class PolicyServiceTest {

    private final PolicyRepository policies = mock(PolicyRepository.class);
    private final PolicyService service = new PolicyService(policies);

    private final CurrentUser customer = new CurrentUser(1L, Role.CUSTOMER, 10L);

    @Test
    void customerListsOnlyOwnPolicies() {
        service.list(customer);

        verify(policies).findByCustomerIdOrderByPolicyNumber(10L);
    }

    @Test
    void anotherCustomersPolicyIsNotFound() {
        assertThatThrownBy(() -> service.get(5L, customer))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(policies).findByIdAndCustomerId(5L, 10L);
    }

    @Test
    void handlerIsDenied() {
        var handler = new CurrentUser(2L, Role.HANDLER, null);

        assertThatThrownBy(() -> service.list(handler)).isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(policies);
    }

    @Test
    void managerIsDenied() {
        var manager = new CurrentUser(3L, Role.MANAGER, null);

        assertThatThrownBy(() -> service.get(5L, manager)).isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(policies);
    }

}