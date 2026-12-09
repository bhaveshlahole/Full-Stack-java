package com.project.Insurance.Controller;
import com.project.Insurance.Entity.Policy;
import com.project.Insurance.Services.PolicyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/policies")
@CrossOrigin("*")
public class PolicyController {
    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Policy> create(@RequestBody Policy policy) {
        return ResponseEntity.ok(policyService.create(policy));
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<Policy> apply(@RequestBody Policy policy) {
        return ResponseEntity.ok(policyService.apply(policy));
    }

    @GetMapping
    public ResponseEntity<List<Policy>> getAll() {
        return ResponseEntity.ok(policyService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessService.canAccessPolicy(#id)")
    public ResponseEntity<Policy> getById(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.getById(id));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Policy>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(policyService.getByCustomerId(customerId));
    }

    @GetMapping("/expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Policy>> getExpired() {
        return ResponseEntity.ok(policyService.getExpiredPolicies());
    }

    @GetMapping("/agent/{agentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<Policy>> getByAgent(@PathVariable Long agentId) {
        return ResponseEntity.ok(policyService.getByAgentId(agentId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Policy> update(@PathVariable Long id, @RequestBody Policy policy) {
        return ResponseEntity.ok(policyService.update(id, policy));
    }

    @PutMapping("/{id}/renew")
    @PreAuthorize("@accessService.canAccessPolicy(#id)")
    public ResponseEntity<Policy> renew(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.renew(id));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("@accessService.canAccessPolicy(#id)")
    public ResponseEntity<Policy> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.cancel(id));
    }

    @PostMapping("/request")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Policy> request(@RequestBody Policy policy) {
        return ResponseEntity.ok(policyService.request(policy));
    }

    @PostMapping("/purchase")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Policy> purchase(@RequestBody Policy policy) {
        return ResponseEntity.ok(policyService.purchase(policy));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Policy> approve(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.approve(id));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Policy> reject(@PathVariable Long id, @RequestParam String reason) {
        return ResponseEntity.ok(policyService.reject(id, reason));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        policyService.delete(id);
        return ResponseEntity.ok("Policy deleted successfully");
    }
}
