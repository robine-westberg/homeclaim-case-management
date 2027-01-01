package se.example.lingonris.claims.claim;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import se.example.lingonris.claims.policy.DamageType;

record CreateClaimRequest(
        @NotNull Long policyId,
        @NotNull DamageType damageType,
        @NotNull @PastOrPresent LocalDate damageDate,
        @NotBlank @Size(max = 2000) String description,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal claimedAmount) {
}