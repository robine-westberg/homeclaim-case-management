package se.example.lingonris.claims.claim;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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

}