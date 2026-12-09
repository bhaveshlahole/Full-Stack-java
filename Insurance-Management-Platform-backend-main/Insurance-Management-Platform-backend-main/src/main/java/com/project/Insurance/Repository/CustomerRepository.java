package com.project.Insurance.Repository;

import com.project.Insurance.Entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Page<Customer> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);

    Optional<Customer> findByUserId(Long userId);

    List<Customer> findByAssignedAgentId(Long agentId);

    List<Customer> findByActive(boolean active);

    @Query("""
        SELECT FUNCTION('DATE_FORMAT', c.createdAt, '%Y-%m'),
               COUNT(c)
        FROM Customer c
        WHERE c.createdAt >= :since
        GROUP BY FUNCTION('DATE_FORMAT', c.createdAt, '%Y-%m')
        ORDER BY FUNCTION('DATE_FORMAT', c.createdAt, '%Y-%m')
    """)
    List<Object[]> countMonthlyGrowth(@Param("since") LocalDateTime since);
}
