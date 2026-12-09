package com.project.Insurance.Security;
import com.project.Insurance.Entity.*;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service("accessService")
public class AccessService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PolicyRepository policyRepository;
    private final ClaimRepository claimRepository;
    private final PremiumPaymentRepository paymentRepository;
    private final DocumentRepository documentRepository;

    public AccessService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            PolicyRepository policyRepository,
            ClaimRepository claimRepository,
            PremiumPaymentRepository paymentRepository,
            DocumentRepository documentRepository) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.policyRepository = policyRepository;
        this.claimRepository = claimRepository;
        this.paymentRepository = paymentRepository;
        this.documentRepository = documentRepository;
    }

    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new AccessDeniedException("Logged-in user not found"));
    }

    public boolean isAdmin() {
        return getCurrentUser().getRole() == Role.ADMIN;
    }

    public boolean isAgent() {
        return getCurrentUser().getRole() == Role.AGENT;
    }

    public boolean canAccessPolicy(Long policyId) {
        if (isAdmin() || isAgent()) {
            return true;
        }
        Policy policy = policyRepository.findById(policyId)
                .orElse(null);
        return policy != null
                && policy.getCustomer() != null
                && policy.getCustomer().getUser() != null
                && policy.getCustomer().getUser().getId()
                .equals(getCurrentUser().getId());
    }

    public boolean canAccessClaim(Long claimId) {
        Claim claim = claimRepository.findById(claimId)
                .orElse(null);
        return claim != null
                && canAccessPolicy(claim.getPolicy().getId());
    }

    public boolean canAccessPayment(Long paymentId) {
        PremiumPayment payment = paymentRepository.findById(paymentId)
                .orElse(null);
        return payment != null
                && canAccessPolicy(payment.getPolicy().getId());
    }

    public boolean canAccessDocument(Long documentId) {
        if (isAdmin() || isAgent()) {
            return true;
        }
        Document document = documentRepository.findById(documentId)
                .orElse(null);
        return document != null
                && document.getCustomer() != null
                && document.getCustomer().getUser() != null
                && document.getCustomer().getUser().getId()
                .equals(getCurrentUser().getId());
    }
}