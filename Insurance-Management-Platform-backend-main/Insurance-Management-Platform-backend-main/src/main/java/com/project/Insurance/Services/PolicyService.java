package com.project.Insurance.Services;
import com.project.Insurance.Entity.Customer;
import com.project.Insurance.Entity.Policy;
import com.project.Insurance.Entity.PremiumPayment;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.PaymentStatus;
import com.project.Insurance.Enum.PolicyStatus;
import com.project.Insurance.Repository.PolicyRepository;
import com.project.Insurance.Repository.PremiumPaymentRepository;
import com.project.Insurance.Security.AccessService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDate;

@Service
public class PolicyService {

    private final PolicyRepository repository;
    private final PremiumPaymentRepository paymentRepository;
    private final AccessService accessService;
    private final CustomerService customerService;
    private final ActivityLogService logService;
    private final NotificationService notificationService;

    public PolicyService(PolicyRepository repository, PremiumPaymentRepository paymentRepository,
                         AccessService accessService,
                         CustomerService customerService, ActivityLogService logService,
                         NotificationService notificationService) {
        this.repository = repository;
        this.paymentRepository = paymentRepository;
        this.accessService = accessService;
        this.customerService = customerService;
        this.logService = logService;
        this.notificationService = notificationService;
    }

    public Policy create(Policy policy) {
        policy.setId(null);
        policy.setStatus(PolicyStatus.ACTIVE);
        if (accessService.isAgent()) {
            policy.setAgent(accessService.getCurrentUser());
        }
        Policy saved = repository.save(policy);
        logService.log(accessService.getCurrentUser(), "CREATE_POLICY", "Created policy: " + policy.getPolicyNumber());
        return saved;
    }

    public Policy apply(Policy policy) {
        policy.setId(null);
        policy.setStatus(PolicyStatus.PENDING_APPROVAL);
        policy.setRejectionReason(null);
        if (accessService.isAgent()) {
            policy.setAgent(accessService.getCurrentUser());
        }
        Policy saved = repository.save(policy);
        logService.log(accessService.getCurrentUser(), "APPLY_POLICY", "Applied policy for customer: " + policy.getCustomer().getFullName());
        return saved;
    }

    public List<Policy> getAll() { return repository.findAll(); }

    public Policy getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Policy not found"));
    }

    public List<Policy> getByCustomerId(Long customerId) { return repository.findByCustomerId(customerId); }

    public List<Policy> getByAgentId(Long agentId) { return repository.findByAgentId(agentId); }

    public Policy update(Long id, Policy policy) {
        Policy old = getById(id);
        old.setPolicyType(policy.getPolicyType());
        old.setPremiumAmount(policy.getPremiumAmount());
        old.setStartDate(policy.getStartDate());
        old.setEndDate(policy.getEndDate());
        return repository.save(old);
    }

    public Policy renew(Long id) {
        Policy policy = getById(id);
        policy.setStatus(PolicyStatus.ACTIVE);
        policy.setEndDate(policy.getEndDate().plusYears(1));
        logService.log(accessService.getCurrentUser(), "RENEW_POLICY", "Renewed policy: " + policy.getPolicyNumber());
        return repository.save(policy);
    }

    public Policy cancel(Long id) {
        Policy policy = getById(id);
        policy.setStatus(PolicyStatus.CANCELLED);
        return repository.save(policy);
    }

    public Policy request(Policy policy) {
        Customer self = customerService.getMe();
        policy.setId(null);
        policy.setCustomer(self);
        policy.setAgent(null);
        policy.setStatus(PolicyStatus.PENDING_APPROVAL);
        policy.setRejectionReason(null);
        return repository.save(policy);
    }

    public Policy purchase(Policy policy) {
        Customer self = customerService.getMe();
        policy.setId(null);
        policy.setCustomer(self);
        policy.setAgent(null);
        policy.setStatus(PolicyStatus.ACTIVE);
        policy.setRejectionReason(null);
        Policy saved = repository.save(policy);

        PremiumPayment payment = new PremiumPayment();
        payment.setPolicy(saved);
        payment.setAmount(policy.getPremiumAmount() != null ? policy.getPremiumAmount() : java.math.BigDecimal.ZERO);
        payment.setDueDate(policy.getStartDate() != null ? policy.getStartDate() : LocalDate.now());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setReceiptNumber("RCP-" + System.currentTimeMillis());
        paymentRepository.save(payment);

        logService.log(accessService.getCurrentUser(), "PURCHASE_POLICY", "Customer purchased policy: " + policy.getPolicyNumber());
        return saved;
    }

    public Policy approve(Long id) {
        Policy policy = getById(id);
        policy.setStatus(PolicyStatus.ACTIVE);
        policy.setRejectionReason(null);
        if (accessService.isAgent()) {
            policy.setAgent(accessService.getCurrentUser());
        }
        Policy saved = repository.save(policy);
        logService.log(accessService.getCurrentUser(), "APPROVE_POLICY", "Approved policy: " + policy.getPolicyNumber());
        if (saved.getCustomer() != null && saved.getCustomer().getUser() != null) {
            notificationService.create(saved.getCustomer().getUser(), "Policy Approved",
                    "Your policy " + saved.getPolicyNumber() + " has been approved and is now active.");
        }
        return saved;
    }

    public Policy reject(Long id, String reason) {
        Policy policy = getById(id);
        policy.setStatus(PolicyStatus.REJECTED);
        policy.setRejectionReason(reason);
        Policy saved = repository.save(policy);
        logService.log(accessService.getCurrentUser(), "REJECT_POLICY", "Rejected policy: " + policy.getPolicyNumber());
        if (saved.getCustomer() != null && saved.getCustomer().getUser() != null) {
            notificationService.create(saved.getCustomer().getUser(), "Policy Rejected",
                    "Your policy " + saved.getPolicyNumber() + " was rejected" + (reason != null ? ": " + reason : ""));
        }
        return saved;
    }

    public List<Policy> getExpiredPolicies() {
        return repository.findByEndDateBeforeAndStatus(LocalDate.now(), PolicyStatus.ACTIVE);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
