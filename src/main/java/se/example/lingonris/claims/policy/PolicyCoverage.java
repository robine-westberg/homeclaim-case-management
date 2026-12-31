package se.example.lingonris.claims.policy;

import java.math.BigDecimal;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
record PolicyCoverage(@Enumerated(EnumType.STRING) DamageType damageType, BigDecimal insuredAmount) {
}