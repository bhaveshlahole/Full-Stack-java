package com.project.Insurance.Repository;
import com.project.Insurance.Enum.PolicyStatus;
import java.time.LocalDate;
import java.util.List;
import com.project.Insurance.Entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyRepository extends JpaRepository<Policy, Long> {
    List<Policy> findByCustomerId(Long customerId);
    List<Policy> findByAgentId(Long agentId);
    List<Policy> findByStatus(PolicyStatus status);
    long countByStatus(PolicyStatus status);
    long countByAgentIdAndStatus(Long agentId, PolicyStatus status);

    List<Policy> findByEndDateBeforeAndStatus(
            LocalDate endDate,
            PolicyStatus status
    );

    @org.springframework.data.jpa.repository.Query(value = """
            SELECT DATE_FORMAT(created_at, '%Y-%m') AS month, COUNT(*) AS total
            FROM policies
            WHERE created_at >= :since
            GROUP BY month
            ORDER BY month
            """, nativeQuery = true)
    List<Object[]> countMonthlyNewPolicies(
            @org.springframework.data.repository.query.Param("since")
            java.time.LocalDateTime since
    );
}
