package com.project.Insurance.Repository;

import com.project.Insurance.Entity.Commission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommissionRepository extends JpaRepository<Commission, Long> {
    List<Commission> findByAgentId(Long agentId);
    List<Commission> findByPolicyId(Long policyId);
}
