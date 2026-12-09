package com.project.Insurance.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import com.project.Insurance.Entity.Claim;
import com.project.Insurance.Enum.ClaimStatus;
import com.project.Insurance.Services.ClaimService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
@CrossOrigin("*")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'AGENT')")
    public ResponseEntity<Claim> submit(@RequestBody Claim claim) {
        return ResponseEntity.ok(claimService.create(claim));
    }

    @GetMapping
    public ResponseEntity<List<Claim>> getAll() {
        return ResponseEntity.ok(claimService.getAllForCurrentUser());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessService.canAccessClaim(#id)")
    public ResponseEntity<Claim> getById(@PathVariable Long id) {
        return ResponseEntity.ok(claimService.getById(id));
    }

    @GetMapping("/policy/{policyId}")
    public ResponseEntity<List<Claim>> getByPolicy(
            @PathVariable Long policyId) {
        return ResponseEntity.ok(claimService.getByPolicyId(policyId));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Claim> updateStatus(
            @PathVariable Long id,
            @RequestParam ClaimStatus status,
            @RequestParam(required = false) String notes) {

        return ResponseEntity.ok(
                claimService.updateStatus(id, status, notes)
        );
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Claim> assign(
            @PathVariable Long id,
            @RequestParam Long agentId) {

        return ResponseEntity.ok(
                claimService.assignAgent(id, agentId)
        );
    }
}
