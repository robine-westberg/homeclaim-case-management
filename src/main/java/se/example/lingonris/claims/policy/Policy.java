package se.example.lingonris.claims.policy;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "policy")
public class Policy {

    @Id
    private Long id;

    private String policyNumber;

    private Long customerId;

    protected Policy() {
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

}