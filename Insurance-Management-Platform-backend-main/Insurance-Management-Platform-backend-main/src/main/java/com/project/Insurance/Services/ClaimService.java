package com.project.Insurance.Services;
import com.project.Insurance.Repository.ClaimRepository;
import com.project.Insurance.Repository.CustomerRepository;
import com.project.Insurance.Repository.PolicyRepository;
import com.project.Insurance.Repository.UserRepository;
import com.project.Insurance.Security.AccessService;
import com.project.Insurance.Entity.Claim;
import com.project.Insurance.Entity.Policy;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.ClaimStatus;
import com.project.Insurance.Enum.Role;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClaimService {

    private final ClaimRepository repository;
    private final AccessService accessService;
    private final AuditActivityService auditActivityService;
    private final UserRepository userRepository;
    private final ActivityLogService logService;
    private final PolicyRepository policyRepository;
    private final CustomerRepository customerRepository;
    private final NotificationService notificationService;

    public ClaimService(ClaimRepository repository, AccessService accessService,
                        AuditActivityService auditActivityService, UserRepository userRepository,
                        ActivityLogService logService, PolicyRepository policyRepository,
                        CustomerRepository customerRepository, NotificationService notificationService) {
        this.repository = repository;
        this.accessService = accessService;
        this.auditActivityService = auditActivityService;
        this.userRepository = userRepository;
        this.logService = logService;
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
        this.notificationService = notificationService;
    }

    public Claim assignAgent(Long claimId, Long agentId) {
        Claim claim = getById(claimId);
        User agent = userRepository.findById(agentId).orElseThrow(() -> new RuntimeException("Agent not found"));
        if (agent.getRole() != Role.AGENT) throw new IllegalArgumentException("User is not an Agent");
        claim.setAssignedAgent(agent);
        claim.setStatus(ClaimStatus.UNDER_REVIEW);
        Claim saved = repository.save(claim);
        auditActivityService.record(accessService.getCurrentUser(), "CLAIM_ASSIGNED", "CLAIM", saved.getId(), "Claim assigned to agent " + agent.getName());
        return saved;
    }

    public Claim create(Claim claim) {
        User currentUser = accessService.getCurrentUser();
        if (currentUser.getRole() == Role.CUSTOMER) {
            Policy policy = policyRepository.findById(claim.getPolicy().getId())
                    .orElseThrow(() -> new RuntimeException("Policy not found"));
            if (policy.getCustomer() == null || policy.getCustomer().getUser() == null
                    || !policy.getCustomer().getUser().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("You can only submit claims for your own policies");
            }
        }
        claim.setId(null);
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setSubmittedAt(LocalDateTime.now());
        logService.log(accessService.getCurrentUser(), "SUBMIT_CLAIM", "Claim submitted for policy: " + claim.getPolicy().getId());
        return repository.save(claim);
    }

    public List<Claim> getAll() { return repository.findAll(); }

    public List<Claim> getAllForCurrentUser() {
        User currentUser = accessService.getCurrentUser();
        if (currentUser.getRole() != Role.CUSTOMER) {
            return repository.findAll();
        }
        return customerRepository.findByUserId(currentUser.getId())
                .map(customer -> repository.findByPolicyCustomerId(customer.getId()))
                .orElseThrow(() -> new RuntimeException("No customer profile is linked to this account. Please contact support."));
    }

    public Claim getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Claim not found"));
    }

    public List<Claim> getByPolicyId(Long policyId) { return repository.findByPolicyId(policyId); }

    public Claim updateStatus(Long id, ClaimStatus status, String notes) {
        Claim claim = getById(id);
        claim.setStatus(status);
        claim.setReviewNotes(notes);
        if (status == ClaimStatus.APPROVED || status == ClaimStatus.REJECTED) {
            claim.setReviewedAt(LocalDateTime.now());
            claim.setReviewedBy(accessService.getCurrentUser());
        }
        Claim saved = repository.save(claim);
        auditActivityService.record(accessService.getCurrentUser(), "CLAIM_STATUS_UPDATED", "CLAIM", saved.getId(), "Claim status changed to " + status);
        logService.log(accessService.getCurrentUser(), "UPDATE_CLAIM_STATUS", "Claim #" + id + " status -> " + status);
        if (saved.getPolicy() != null && saved.getPolicy().getCustomer() != null
                && saved.getPolicy().getCustomer().getUser() != null) {
            notificationService.create(saved.getPolicy().getCustomer().getUser(), "Claim " + status,
                    "Your claim #" + saved.getId() + " for policy " + saved.getPolicy().getPolicyNumber()
                            + " is now " + status + (notes != null ? ". " + notes : ""));
        }
        return saved;
    }

    public Claim assist(Long id, String notes) {
        Claim claim = getById(id);
        claim.setReviewNotes(notes);
        claim.setAssignedAgent(accessService.getCurrentUser());
        Claim saved = repository.save(claim);
        logService.log(accessService.getCurrentUser(), "ASSIST_CLAIM", "Agent assisted with claim #" + id);
        return saved;
    }
}
