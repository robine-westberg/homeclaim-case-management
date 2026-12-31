package se.example.lingonris.claims.claim;

import se.example.lingonris.claims.policy.DamageType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

record ClaimResponse(Long id, String diaryNumber, String policyNumber, DamageType damageType,
                     LocalDate damageDate, String description, BigDecimal claimedAmount, ClaimStatus status,
                     Instant createdAt) {

    static ClaimResponse from(Claim claim) {
        return new ClaimResponse(claim.getId(), claim.getDiaryNumber(), claim.getPolicy().getPolicyNumber(),
                claim.getDamageType(), claim.getDamageDate(), claim.getDescription(), claim.getClaimedAmount(),
                claim.getStatus(), claim.getCreatedAt());
    }

}