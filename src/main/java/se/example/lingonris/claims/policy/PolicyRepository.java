package se.example.lingonris.claims.policy;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface PolicyRepository extends JpaRepository<Policy, Long> {

    @EntityGraph(attributePaths = "coverages")
    List<Policy> findByCustomerIdOrderByPolicyNumber(Long customerId);

    @EntityGraph(attributePaths = "coverages")
    Optional<Policy> findByIdAndCustomerId(Long id, Long customerId);

}