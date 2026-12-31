package se.example.lingonris.claims.policy;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.example.lingonris.claims.security.CurrentUserService;

@RestController
@RequestMapping("/api/v1/policies")
class PolicyController {

    private final PolicyService policyService;
    private final CurrentUserService currentUsers;

    PolicyController(PolicyService policyService, CurrentUserService currentUsers) {
        this.policyService = policyService;
        this.currentUsers = currentUsers;
    }

    @GetMapping
    List<PolicyResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return policyService.list(currentUsers.resolve(jwt));
    }

    @GetMapping("/{id}")
    PolicyResponse get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return policyService.get(id, currentUsers.resolve(jwt));
    }

}