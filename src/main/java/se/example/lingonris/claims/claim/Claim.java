package se.example.lingonris.claims.claim;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import se.example.lingonris.claims.policy.DamageType;
import se.example.lingonris.claims.policy.Policy;

@Entity
@Table(name = "claim")
class Claim {

    @Id
    private Long id;

    private String diaryNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    @Enumerated(EnumType.STRING)
    private DamageType damageType;

    private LocalDate damageDate;

    private String description;

    private BigDecimal claimedAmount;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    private Long handlerId;

    private Instant createdAt;

    protected Claim() {
    }

    Long getId() {
        return id;
    }

    String getDiaryNumber() {
        return diaryNumber;
    }

    Policy getPolicy() {
        return policy;
    }

    DamageType getDamageType() {
        return damageType;
    }

    LocalDate getDamageDate() {
        return damageDate;
    }

    String getDescription() {
        return description;
    }

    BigDecimal getClaimedAmount() {
        return claimedAmount;
    }

    ClaimStatus getStatus() {
        return status;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

}