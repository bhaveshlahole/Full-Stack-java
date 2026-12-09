package com.project.Insurance.Services;

import com.project.Insurance.Entity.*;
import com.project.Insurance.Enum.ClaimStatus;
import com.project.Insurance.Enum.PaymentStatus;
import com.project.Insurance.Enum.PolicyStatus;
import com.project.Insurance.Repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ReportService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PolicyRepository policyRepository;
    private final ClaimRepository claimRepository;
    private final PremiumPaymentRepository paymentRepository;
    private final CommissionRepository commissionRepository;

    public ReportService(UserRepository userRepository, CustomerRepository customerRepository,
                         PolicyRepository policyRepository, ClaimRepository claimRepository,
                         PremiumPaymentRepository paymentRepository, CommissionRepository commissionRepository) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.policyRepository = policyRepository;
        this.claimRepository = claimRepository;
        this.paymentRepository = paymentRepository;
        this.commissionRepository = commissionRepository;
    }

    public Map<String, Object> getRevenueReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalPremiumCollected", paymentRepository.findByPaymentStatus(PaymentStatus.PAID).stream()
                .map(PremiumPayment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.put("totalCommissionsPaid", commissionRepository.findAll().stream()
                .map(Commission::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        report.put("totalPolicies", policyRepository.count());
        report.put("activePolicies", policyRepository.findByStatus(PolicyStatus.ACTIVE).size());
        return report;
    }

    public Map<String, Object> getCustomerReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalCustomers", customerRepository.count());
        report.put("activeCustomers", customerRepository.findByActive(true).size());
        report.put("customersWithPolicies", policyRepository.findAll().stream()
                .map(p -> p.getCustomer().getId()).distinct().count());
        return report;
    }

    public List<Map<String, Object>> getAgentPerformanceReport() {
        List<User> agents = userRepository.findByRole(com.project.Insurance.Enum.Role.AGENT);
        List<Map<String, Object>> perf = new ArrayList<>();
        for (User agent : agents) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("agentId", agent.getId());
            entry.put("agentName", agent.getName());
            entry.put("assignedCustomers", customerRepository.findByAssignedAgentId(agent.getId()).size());
            entry.put("policiesSold", policyRepository.findByAgentId(agent.getId()).size());
            entry.put("totalCommission", commissionRepository.findByAgentId(agent.getId()).stream()
                    .map(Commission::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
            perf.add(entry);
        }
        return perf;
    }

    public Map<String, Object> getClaimReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalClaims", claimRepository.count());
        report.put("submitted", claimRepository.findByStatus(ClaimStatus.SUBMITTED).size());
        report.put("underReview", claimRepository.findByStatus(ClaimStatus.UNDER_REVIEW).size());
        report.put("approved", claimRepository.findByStatus(ClaimStatus.APPROVED).size());
        report.put("rejected", claimRepository.findByStatus(ClaimStatus.REJECTED).size());
        report.put("totalClaimAmount", claimRepository.findAll().stream()
                .map(Claim::getClaimAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        return report;
    }

    public Map<String, Object> getPolicyReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalPolicies", policyRepository.count());
        for (PolicyStatus status : PolicyStatus.values()) {
            report.put(status.name().toLowerCase(), policyRepository.findByStatus(status).size());
        }
        return report;
    }
}
