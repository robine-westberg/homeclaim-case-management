package se.example.lingonris.claims.claim;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ClaimRepository extends JpaRepository<Claim, Long> {

    @EntityGraph(attributePaths = "policy")
    List<Claim> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "policy")
    List<Claim> findByHandlerIdOrderByCreatedAtDesc(Long handlerId);

    @EntityGraph(attributePaths = "policy")
    List<Claim> findByPolicyCustomerIdOrderByCreatedAtDesc(Long customerId);

    Optional<Claim> findByIdAndHandlerId(Long id, Long handlerId);

    Optional<Claim> findByIdAndPolicyCustomerId(Long id, Long customerId);

    @Query(value = "SELECT nextval('claim_diary_number_seq')", nativeQuery = true)
    long nextDiarySequence();

}