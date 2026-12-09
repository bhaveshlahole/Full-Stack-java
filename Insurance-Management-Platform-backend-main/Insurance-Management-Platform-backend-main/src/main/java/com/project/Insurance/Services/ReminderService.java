package com.project.Insurance.Services;

import com.project.Insurance.Entity.Policy;
import com.project.Insurance.Entity.PremiumPayment;
import com.project.Insurance.Enum.PaymentStatus;
import com.project.Insurance.Enum.PolicyStatus;
import com.project.Insurance.Repository.PolicyRepository;
import com.project.Insurance.Repository.PremiumPaymentRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReminderService {

    private final PolicyRepository policyRepository;
    private final PremiumPaymentRepository paymentRepository;
    private final NotificationService notificationService;

    public ReminderService(
            PolicyRepository policyRepository,
            PremiumPaymentRepository paymentRepository,
            NotificationService notificationService) {

        this.policyRepository = policyRepository;
        this.paymentRepository = paymentRepository;
        this.notificationService = notificationService;
    }

    // Runs every day at 9:00 AM.
    @Scheduled(cron = "0 0 9 * * *")
    public void checkExpiredPoliciesAndOverduePayments() {

        List<Policy> expiredPolicies =
                policyRepository.findByEndDateBeforeAndStatus(
                        LocalDate.now(),
                        PolicyStatus.ACTIVE
                );

        for (Policy policy : expiredPolicies) {
            policy.setStatus(PolicyStatus.EXPIRED);
            policyRepository.save(policy);

            if (policy.getCustomer().getUser() != null) {
                notificationService.create(
                        policy.getCustomer().getUser(),
                        "Policy Expired",
                        "Your policy " + policy.getPolicyNumber() +
                                " has expired."
                );
            }
        }

        List<PremiumPayment> overduePayments =
                paymentRepository.findByDueDateBeforeAndPaymentStatus(
                        LocalDate.now(),
                        PaymentStatus.PENDING
                );

        for (PremiumPayment payment : overduePayments) {
            payment.setPaymentStatus(PaymentStatus.OVERDUE);
            paymentRepository.save(payment);

            Policy policy = payment.getPolicy();

            if (policy.getCustomer().getUser() != null) {
                notificationService.create(
                        policy.getCustomer().getUser(),
                        "Premium Payment Overdue",
                        "Your premium payment for policy " +
                                policy.getPolicyNumber() +
                                " is overdue."
                );
            }
        }
    }
}