package com.project.Insurance.Services;

import com.project.Insurance.Entity.PremiumPayment;
import com.project.Insurance.Enum.PaymentStatus;
import com.project.Insurance.Repository.PremiumPaymentRepository;
import com.project.Insurance.Security.AccessService;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

import static com.project.Insurance.Enum.PaymentStatus.PENDING;
import static com.project.Insurance.Enum.PaymentStatus.OVERDUE;
import java.util.Arrays;

@Service
public class PremiumPaymentService {

    private final PremiumPaymentRepository repository;
    private final ActivityLogService logService;
    private final AccessService accessService;

    public PremiumPaymentService(PremiumPaymentRepository repository,
                                  ActivityLogService logService,
                                  AccessService accessService) {
        this.repository = repository;
        this.logService = logService;
        this.accessService = accessService;
    }

    public PremiumPayment create(PremiumPayment payment) {
        payment.setId(null);
        payment.setPaymentStatus(PaymentStatus.PENDING);
        logService.log(accessService.getCurrentUser(), "RECORD_PAYMENT", "Payment recorded for policy: " + payment.getPolicy().getId());
        return repository.save(payment);
    }

    public List<PremiumPayment> getAll() { return repository.findAll(); }

    public PremiumPayment getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    public List<PremiumPayment> getByPolicyId(Long policyId) { return repository.findByPolicyId(policyId); }

    public PremiumPayment markAsPaid(Long id) {
        PremiumPayment payment = getById(id);
        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setPaymentDate(LocalDate.now());
        return repository.save(payment);
    }

    public PremiumPayment verify(Long id) {
        PremiumPayment payment = getById(id);
        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setPaymentDate(LocalDate.now());
        logService.log(accessService.getCurrentUser(), "VERIFY_PAYMENT", "Verified payment #" + id);
        return repository.save(payment);
    }

    public List<PremiumPayment> getDueForAgent(Long agentId) {
        return repository.findByAgentIdAndPaymentStatusIn(agentId, Arrays.asList(PENDING, OVERDUE));
    }

    public PremiumPayment refund(Long id) {
        PremiumPayment payment = getById(id);
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setPaymentDate(null);
        logService.log(accessService.getCurrentUser(), "REFUND_PAYMENT", "Refunded payment #" + id);
        return repository.save(payment);
    }
}
