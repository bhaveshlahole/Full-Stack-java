package com.project.Insurance.Repository;

import com.project.Insurance.Entity.Claim;
import com.project.Insurance.Enum.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByPolicyId(Long policyId);
    List<Claim> findByPolicyCustomerId(Long customerId);
    List<Claim> findByStatus(ClaimStatus status);
    long countByStatus(ClaimStatus status);
    long countByAssignedAgentId(Long agentId);
    long countByAssignedAgentIdAndStatus(Long agentId, ClaimStatus status);

    @org.springframework.data.jpa.repository.Query(value = """
            SELECT DATE_FORMAT(submitted_at, '%Y-%m') AS month, COUNT(*) AS total
            FROM claims
            WHERE submitted_at >= :since
            GROUP BY month
            ORDER BY month
            """, nativeQuery = true)
    List<Object[]> countMonthlyClaims(
            @org.springframework.data.repository.query.Param("since")
            java.time.LocalDateTime since
    );
}
