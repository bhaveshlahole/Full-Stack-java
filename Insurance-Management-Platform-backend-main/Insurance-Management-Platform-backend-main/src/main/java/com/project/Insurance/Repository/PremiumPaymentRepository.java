package com.project.Insurance.Repository;

import com.project.Insurance.Entity.PremiumPayment;
import com.project.Insurance.Enum.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface PremiumPaymentRepository
        extends JpaRepository<PremiumPayment, Long> {

    List<PremiumPayment> findByPolicyId(Long policyId);

    List<PremiumPayment> findByPolicyCustomerId(Long customerId);

    List<PremiumPayment> findByPaymentStatus(PaymentStatus paymentStatus);

    long countByPaymentStatus(PaymentStatus paymentStatus);

    List<PremiumPayment> findByDueDateBeforeAndPaymentStatus(
            LocalDate dueDate,
            PaymentStatus paymentStatus
    );

    @Query("""
           SELECT COALESCE(SUM(p.amount), 0)
           FROM PremiumPayment p
           WHERE p.paymentStatus = :status
           """)
    BigDecimal sumByPaymentStatus(
            @Param("status") PaymentStatus status
    );

    @Query(value = """
            SELECT DATE_FORMAT(payment_date, '%Y-%m') AS month,
                   COALESCE(SUM(amount), 0) AS total
            FROM premium_payments
            WHERE payment_status = 'PAID'
              AND payment_date >= :since
            GROUP BY month
            ORDER BY month
            """, nativeQuery = true)
    List<Object[]> sumMonthlyPremiumCollected(@Param("since") LocalDate since);

    @Query("SELECT p FROM PremiumPayment p WHERE p.policy.customer.assignedAgent.id = :agentId AND p.paymentStatus IN :statuses")
    List<PremiumPayment> findByAgentIdAndPaymentStatusIn(@Param("agentId") Long agentId, @Param("statuses") List<PaymentStatus> statuses);

    List<PremiumPayment> findByPolicyCustomerAssignedAgentIdAndPaymentStatus(Long agentId, PaymentStatus status);

    List<PremiumPayment> findByPolicyCustomerAssignedAgentIdAndDueDate(Long agentId, LocalDate dueDate);

    @Query("""
           SELECT COALESCE(SUM(p.amount), 0)
           FROM PremiumPayment p
           WHERE p.policy.customer.assignedAgent.id = :agentId
             AND p.paymentStatus = :status
           """)
    BigDecimal sumByPolicyCustomerAssignedAgentIdAndPaymentStatus(@Param("agentId") Long agentId, @Param("status") PaymentStatus status);
}
