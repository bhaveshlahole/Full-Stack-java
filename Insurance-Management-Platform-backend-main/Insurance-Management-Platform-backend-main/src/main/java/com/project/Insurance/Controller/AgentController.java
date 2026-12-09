package com.project.Insurance.Controller;

import com.project.Insurance.Dto.CreateEmployeeRequest;
import com.project.Insurance.Entity.Commission;
import com.project.Insurance.Entity.Customer;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Services.AgentService;
import com.project.Insurance.Services.ActivityLogService;
import com.project.Insurance.Security.AccessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/agents")
@CrossOrigin("*")
public class AgentController {

    private final AgentService agentService;
    private final AccessService accessService;

    public AgentController(AgentService agentService, AccessService accessService) {
        this.agentService = agentService;
        this.accessService = accessService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> register(@Valid @RequestBody CreateEmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agentService.registerAgent(request, accessService.getCurrentUser()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getAll() {
        return ResponseEntity.ok(agentService.getAllAgents());
    }

    @GetMapping("/search")
    public ResponseEntity<List<User>> search(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "") String keyword) {
        String term = !keyword.isEmpty() ? keyword : q;
        return ResponseEntity.ok(agentService.searchAgents(term));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return ResponseEntity.ok(agentService.getAgent(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> update(@PathVariable Long id, @RequestBody User user) {
        return ResponseEntity.ok(agentService.updateAgent(id, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        agentService.deleteAgent(id);
        return ResponseEntity.ok("Agent deactivated successfully");
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> activate(@PathVariable Long id) {
        return ResponseEntity.ok(agentService.setAgentActive(id, true));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(agentService.setAgentActive(id, false));
    }

    @GetMapping("/{id}/customers")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<Customer>> getCustomers(@PathVariable Long id) {
        return ResponseEntity.ok(agentService.getAssignedCustomers(id));
    }

    @PostMapping("/{agentId}/assign-customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> assignCustomer(@PathVariable Long agentId, @PathVariable Long customerId) {
        agentService.assignCustomer(agentId, customerId, accessService.getCurrentUser());
        return ResponseEntity.ok("Customer assigned to agent");
    }

    @GetMapping("/{id}/commission")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<Commission>> getCommission(@PathVariable Long id) {
        return ResponseEntity.ok(agentService.getAgentCommission(id));
    }

    @GetMapping("/{id}/commission/total")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Map<String, BigDecimal>> getTotalCommission(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("total", agentService.getTotalCommission(id)));
    }

    @GetMapping("/{id}/performance")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Map<String, Object>> getPerformance(@PathVariable Long id) {
        return ResponseEntity.ok(agentService.getAgentPerformance(id));
    }

    @PutMapping("/{id}/profile")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<User> updateProfile(@PathVariable Long id, @RequestBody Map<String, String> body) {
        if (!accessService.getCurrentUser().getId().equals(id)) {
            throw new org.springframework.security.access.AccessDeniedException("You can only edit your own profile");
        }
        return ResponseEntity.ok(agentService.updateProfile(id, body.get("name"), body.get("phone"), body.get("address")));
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<String> changePassword(@PathVariable Long id, @RequestParam String newPassword) {
        if (!accessService.getCurrentUser().getId().equals(id)) {
            throw new org.springframework.security.access.AccessDeniedException("You can only change your own password");
        }
        agentService.changePassword(id, newPassword);
        return ResponseEntity.ok("Password changed successfully");
    }
}
