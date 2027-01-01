package se.example.lingonris.claims.claim;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import se.example.lingonris.claims.audit.AuditService;
import se.example.lingonris.claims.common.ResourceNotFoundException;
import se.example.lingonris.claims.policy.DamageType;
import se.example.lingonris.claims.policy.Policy;
import se.example.lingonris.claims.policy.PolicyService;
import se.example.lingonris.claims.security.CurrentUser;
import se.example.lingonris.claims.security.Role;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

class ClaimServiceTest {

    private final ClaimRepository claims = mock(ClaimRepository.class);
    private final PolicyService policies = mock(PolicyService.class);
    private final AuditService audit = mock(AuditService.class);
    private final Clock clock = Clock.fixed(Instant.parse("2027-01-01T10:00:00Z"), ZoneOffset.UTC);
    private final ClaimService service = new ClaimService(claims, policies, audit, clock);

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

    @Test
    void newClaimIsReceivedAndLogged() {
        when(policies.requireOwned(4L, 10L)).thenReturn(mock(Policy.class));
        when(claims.nextDiarySequence()).thenReturn(7L);
        when(claims.save(any(Claim.class))).thenAnswer(call -> call.getArgument(0));

        var created = service.create(request(), customer);

        assertThat(created.diaryNumber()).isEqualTo("LF-2027-000007");
        assertThat(created.status()).isEqualTo(ClaimStatus.RECEIVED);
        verify(audit).record(null, 1L, "CREATED", null, "RECEIVED");
    }

    @Test
    void handlerCannotCreateClaims() {
        assertThatThrownBy(() -> service.create(request(), handler))
                .isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(claims, policies, audit);
    }

    private static CreateClaimRequest request() {
        return new CreateClaimRequest(4L, DamageType.GLASS, LocalDate.of(2026, 12, 20), "Broken window",
                new BigDecimal("3000"));
    }
}