package se.example.lingonris.claims.claim;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import se.example.lingonris.claims.audit.ClaimEventResponse;
import se.example.lingonris.claims.security.CurrentUserService;

@RestController
@RequestMapping("/api/v1/claims")
class ClaimController {

    private final ClaimService claimService;
    private final CurrentUserService currentUsers;

    ClaimController(ClaimService claimService, CurrentUserService currentUsers) {
        this.claimService = claimService;
        this.currentUsers = currentUsers;
    }

    @GetMapping
    List<ClaimResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return claimService.list(currentUsers.resolve(jwt));
    }

    @GetMapping("/{id}")
    ClaimResponse get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return claimService.get(id, currentUsers.resolve(jwt));
    }

    @PostMapping
    ResponseEntity<ClaimResponse> create(@Valid @RequestBody CreateClaimRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        var claim = claimService.create(request, currentUsers.resolve(jwt));
        return ResponseEntity.created(URI.create("/api/v1/claims/" + claim.id())).body(claim);
    }

    @GetMapping("/{id}/events")
    List<ClaimEventResponse> events(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return claimService.events(id, currentUsers.resolve(jwt));
    }
}