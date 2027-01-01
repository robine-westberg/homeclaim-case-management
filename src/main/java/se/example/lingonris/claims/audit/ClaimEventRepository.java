package se.example.lingonris.claims.audit;

import java.util.List;

import org.springframework.data.repository.Repository;

/** Deliberately has no update or delete methods. */
interface ClaimEventRepository extends Repository<ClaimEvent, Long> {

    ClaimEvent save(ClaimEvent event);

    List<ClaimEvent> findByClaimIdOrderByOccurredAtAscIdAsc(Long claimId);

}