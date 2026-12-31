package se.example.lingonris.claims.claim;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.jupiter.api.Test;
import se.example.lingonris.claims.common.ResourceNotFoundException;
import se.example.lingonris.claims.security.CurrentUser;
import se.example.lingonris.claims.security.Role;

class ClaimServiceTest {

    private final ClaimRepository claims = mock(ClaimRepository.class);
    private final ClaimService service = new ClaimService(claims);

    private final CurrentUser customer = new CurrentUser(1L, Role.CUSTOMER, 10L);
    private final CurrentUser handler = new CurrentUser(2L, Role.HANDLER, null);
    private final CurrentUser manager = new CurrentUser(3L, Role.MANAGER, null);

    @Test
    void customerListsOnlyOwnClaims() {
        service.list(customer);

        verify(claims).findByPolicyCustomerIdOrderByCreatedAtDesc(10L);
        verifyNoMoreInteractions(claims);
    }

    @Test
    void handlerListsOnlyAssignedClaims() {
        service.list(handler);

        verify(claims).findByHandlerIdOrderByCreatedAtDesc(2L);
        verifyNoMoreInteractions(claims);
    }

    @Test
    void managerListsAllClaims() {
        service.list(manager);

        verify(claims).findAllByOrderByCreatedAtDesc();
        verifyNoMoreInteractions(claims);
    }

    @Test
    void claimOutsideTheUsersScopeIsNotFound() {
        // The mock returns an empty Optional for every lookup.
        assertThatThrownBy(() -> service.get(5L, handler))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(claims).findByIdAndHandlerId(5L, 2L);
        verifyNoMoreInteractions(claims);
    }

}