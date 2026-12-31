package se.example.lingonris.claims.policy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

record PolicyResponse(Long id, String policyNumber, LocalDate validFrom, LocalDate validTo,
                      BigDecimal deductible, List<Coverage> coverages) {

    record Coverage(DamageType damageType, BigDecimal insuredAmount) {
    }

    static PolicyResponse from(Policy policy) {
        var coverages = policy.getCoverages().stream()
                .sorted(Comparator.comparing(PolicyCoverage::damageType))
                .map(c -> new Coverage(c.damageType(), c.insuredAmount()))
                .toList();
        return new PolicyResponse(policy.getId(), policy.getPolicyNumber(), policy.getValidFrom(),
                policy.getValidTo(), policy.getDeductible(), coverages);
    }

}