package com.project.Insurance.Services;

import com.project.Insurance.Dto.DashboardResponse;
import com.project.Insurance.Dto.MonthlyReportEntry;
import com.project.Insurance.Enum.ClaimStatus;
import com.project.Insurance.Enum.PaymentStatus;
import com.project.Insurance.Enum.PolicyStatus;
import com.project.Insurance.Repository.*;

import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Repository.UserRepository;
import com.project.Insurance.Security.AccessService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class DashboardService {

    private final CustomerRepository customerRepository;
    private final PolicyRepository policyRepository;
    private final ClaimRepository claimRepository;
    private final PremiumPaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final AccessService accessService;

    public DashboardService(
            CustomerRepository customerRepository,
            PolicyRepository policyRepository,
            ClaimRepository claimRepository,
            PremiumPaymentRepository paymentRepository,
            UserRepository userRepository,
            DocumentRepository documentRepository,
            AccessService accessService) {

        this.customerRepository = customerRepository;
        this.policyRepository = policyRepository;
        this.claimRepository = claimRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
        this.accessService = accessService;
    }

    public Map<String, Object> getDashboardData() {
        Map<String, Object> data = new HashMap<>();

        BigDecimal premiumCollected =
                paymentRepository.sumByPaymentStatus(PaymentStatus.PAID);

        data.put("totalCustomers", customerRepository.count());
        data.put("totalAgents", userRepository.findByRole(Role.AGENT).size());
        data.put("totalAgents", userRepository.findByRole(Role.AGENT).size());
        data.put("activePolicies",
                policyRepository.countByStatus(PolicyStatus.ACTIVE));
        data.put("expiredPolicies",
                policyRepository.countByStatus(PolicyStatus.EXPIRED));
        data.put("totalClaims", claimRepository.count());
        data.put("submittedClaims",
                claimRepository.countByStatus(ClaimStatus.SUBMITTED));
        data.put("approvedClaims",
                claimRepository.countByStatus(ClaimStatus.APPROVED));
        data.put("rejectedClaims",
                claimRepository.countByStatus(ClaimStatus.REJECTED));
        data.put("overduePayments",
                paymentRepository.countByPaymentStatus(
                        PaymentStatus.OVERDUE
                ));
        data.put("premiumCollected", premiumCollected);

        return data;
    }

    public Map<String, Object> getAgentDashboardData() {
        User agent = accessService.getCurrentUser();
        Long agentId = agent.getId();

        long myCustomers = customerRepository.findByAssignedAgentId(agentId).size();
        long myPolicies = policyRepository.countByAgentIdAndStatus(agentId, PolicyStatus.ACTIVE);
        long overduePremiums = paymentRepository.findByAgentIdAndPaymentStatusIn(
                agentId, List.of(PaymentStatus.PENDING, PaymentStatus.OVERDUE)).size();
        long assignedClaims = claimRepository.countByAssignedAgentId(agentId);
        long submittedClaims = claimRepository.countByAssignedAgentIdAndStatus(agentId, ClaimStatus.SUBMITTED);
        long pendingVerifications = documentRepository.countByCustomer_AssignedAgent_IdAndVerified(agentId, false);
        long todaysPremiumDue = paymentRepository
                .findByPolicyCustomerAssignedAgentIdAndDueDate(agentId, LocalDate.now()).size();

        Map<String, Object> data = new HashMap<>();
        data.put("myCustomers", myCustomers);
        data.put("myPolicies", myPolicies);
        data.put("activePolicies", myPolicies);
        data.put("assignedClaims", assignedClaims);
        data.put("submittedClaims", submittedClaims);
        data.put("pendingVerifications", pendingVerifications);
        data.put("todaysPremiumDue", todaysPremiumDue);
        data.put("overduePayments", overduePremiums);
        data.put("overduePremiums", overduePremiums);
        data.put("pendingApprovals", policyRepository.countByAgentIdAndStatus(agentId, PolicyStatus.PENDING_APPROVAL));
        data.put("totalCommission", paymentRepository.sumByPolicyCustomerAssignedAgentIdAndPaymentStatus(agentId, PaymentStatus.PAID));

        return data;
    }

    public Map<String, Object> getCustomerDashboardData() {
        User currentUser = accessService.getCurrentUser();
        Map<String, Object> data = new HashMap<>();

        customerRepository.findByUserId(currentUser.getId()).ifPresent(customer -> {
            Long customerId = customer.getId();
            data.put("activePolicies", policyRepository.findByCustomerId(customerId).stream()
                    .filter(p -> p.getStatus() == PolicyStatus.ACTIVE).count());
            data.put("submittedClaims", claimRepository.findByPolicyCustomerId(customerId).stream()
                    .filter(c -> c.getStatus() == ClaimStatus.SUBMITTED).count());
            data.put("overduePayments", paymentRepository.findByPolicyCustomerId(customerId).stream()
                    .filter(p -> p.getPaymentStatus() == PaymentStatus.OVERDUE ||
                                 p.getPaymentStatus() == PaymentStatus.PENDING).count());
        });

        data.putIfAbsent("activePolicies", 0L);
        data.putIfAbsent("submittedClaims", 0L);
        data.putIfAbsent("overduePayments", 0L);

        return data;
    }

    public DashboardResponse getDashboard() {
        return new DashboardResponse(
                customerRepository.count(),
                policyRepository.countByStatus(PolicyStatus.ACTIVE),
                policyRepository.countByStatus(PolicyStatus.EXPIRED),
                claimRepository.countByStatus(ClaimStatus.SUBMITTED),
                claimRepository.countByStatus(ClaimStatus.APPROVED),
                claimRepository.countByStatus(ClaimStatus.REJECTED),
                paymentRepository.countByPaymentStatus(PaymentStatus.OVERDUE),
                paymentRepository.sumByPaymentStatus(PaymentStatus.PAID)
        );
    }

    // ---- Customer growth: new signups per month, last N months ----
    public Map<String, Long> getCustomerGrowth(int months) {
        LocalDateTime since = LocalDate.now()
                .minusMonths(months)
                .withDayOfMonth(1)
                .atStartOfDay();

        Map<String, Long> result = new TreeMap<>();

        for (Object[] row : customerRepository.countMonthlyGrowth(since)) {
            result.put((String) row[0], ((Number) row[1]).longValue());
        }

        return result;
    }

    // ---- Monthly business report: customers, policies, claims, premium ----
    public List<MonthlyReportEntry> getMonthlyReport(int months) {
        LocalDateTime since = LocalDate.now()
                .minusMonths(months)
                .withDayOfMonth(1)
                .atStartOfDay();

        Map<String, Long> customersByMonth = new TreeMap<>();
        for (Object[] row : customerRepository.countMonthlyGrowth(since)) {
            customersByMonth.put((String) row[0], ((Number) row[1]).longValue());
        }

        Map<String, Long> policiesByMonth = new TreeMap<>();
        for (Object[] row : policyRepository.countMonthlyNewPolicies(since)) {
            policiesByMonth.put((String) row[0], ((Number) row[1]).longValue());
        }

        Map<String, Long> claimsByMonth = new TreeMap<>();
        for (Object[] row : claimRepository.countMonthlyClaims(since)) {
            claimsByMonth.put((String) row[0], ((Number) row[1]).longValue());
        }

        Map<String, BigDecimal> premiumByMonth = new TreeMap<>();
        for (Object[] row :
                paymentRepository.sumMonthlyPremiumCollected(since.toLocalDate())) {
            premiumByMonth.put((String) row[0], (BigDecimal) row[1]);
        }

        // Union of all months that appear anywhere, sorted
        Map<String, MonthlyReportEntry> merged = new TreeMap<>();

        for (String month : customersByMonth.keySet()) {
            merged.putIfAbsent(month, blankEntry(month));
        }
        for (String month : policiesByMonth.keySet()) {
            merged.putIfAbsent(month, blankEntry(month));
        }
        for (String month : claimsByMonth.keySet()) {
            merged.putIfAbsent(month, blankEntry(month));
        }
        for (String month : premiumByMonth.keySet()) {
            merged.putIfAbsent(month, blankEntry(month));
        }

        List<MonthlyReportEntry> report = new java.util.ArrayList<>();

        for (String month : merged.keySet()) {
            report.add(new MonthlyReportEntry(
                    month,
                    customersByMonth.getOrDefault(month, 0L),
                    policiesByMonth.getOrDefault(month, 0L),
                    claimsByMonth.getOrDefault(month, 0L),
                    premiumByMonth.getOrDefault(month, BigDecimal.ZERO)
            ));
        }

        return report;
    }

    private MonthlyReportEntry blankEntry(String month) {
        return new MonthlyReportEntry(month, 0, 0, 0, BigDecimal.ZERO);
    }
}