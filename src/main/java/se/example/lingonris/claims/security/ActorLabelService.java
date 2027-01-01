package se.example.lingonris.claims.security;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

/** How an actor is shown in the change log: a handler reference or just "CUSTOMER", never a name. */
@Service
public class ActorLabelService {

    private final UserAccountRepository accounts;

    ActorLabelService(UserAccountRepository accounts) {
        this.accounts = accounts;
    }

    public Map<Long, String> labelsFor(Collection<Long> userIds) {
        return accounts.findAllById(userIds).stream()
                .collect(Collectors.toMap(UserAccount::getId,
                        account -> account.getRole() == Role.CUSTOMER ? "CUSTOMER" : account.getHandlerReference()));
    }

}