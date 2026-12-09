package com.project.Insurance.Controller;
import com.project.Insurance.Entity.PremiumPayment;
import com.project.Insurance.Services.PremiumPaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin("*")
public class PremiumPaymentController {
    private final PremiumPaymentService paymentService;

    public PremiumPaymentController(PremiumPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<PremiumPayment> create(@RequestBody PremiumPayment payment) {
        return ResponseEntity.ok(paymentService.create(payment));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<PremiumPayment>> getAll() {
        return ResponseEntity.ok(paymentService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessService.canAccessPayment(#id)")
    public ResponseEntity<PremiumPayment> getById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    @GetMapping("/policy/{policyId}")
    public ResponseEntity<List<PremiumPayment>> getByPolicy(@PathVariable Long policyId) {
        return ResponseEntity.ok(paymentService.getByPolicyId(policyId));
    }

    @PutMapping("/{id}/pay")
    @PreAuthorize("@accessService.canAccessPayment(#id)")
    public ResponseEntity<PremiumPayment> pay(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.markAsPaid(id));
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PremiumPayment> verify(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.verify(id));
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PremiumPayment> refund(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.refund(id));
    }

    @GetMapping("/due/agent/{agentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<PremiumPayment>> getDueForAgent(@PathVariable Long agentId) {
        return ResponseEntity.ok(paymentService.getDueForAgent(agentId));
    }
}
