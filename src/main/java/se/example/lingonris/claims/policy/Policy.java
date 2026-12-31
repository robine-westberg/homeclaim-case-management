package se.example.lingonris.claims.policy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "policy")
public class Policy {

    @Id
    private Long id;

    private String policyNumber;

    private Long customerId;

    private LocalDate validFrom;

    private LocalDate validTo;

    private BigDecimal deductible;

    @ElementCollection
    @CollectionTable(name = "policy_coverage", joinColumns = @JoinColumn(name = "policy_id"))
    private Set<PolicyCoverage> coverages = new HashSet<>();

    protected Policy() {
    }

    Long getId() {
        return id;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    LocalDate getValidFrom() {
        return validFrom;
    }

    LocalDate getValidTo() {
        return validTo;
    }

    BigDecimal getDeductible() {
        return deductible;
    }

    Set<PolicyCoverage> getCoverages() {
        return coverages;
    }

}