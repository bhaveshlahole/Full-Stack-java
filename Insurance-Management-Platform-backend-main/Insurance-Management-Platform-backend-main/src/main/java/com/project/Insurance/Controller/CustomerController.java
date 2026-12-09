package com.project.Insurance.Controller;

import com.project.Insurance.Entity.Customer;
import com.project.Insurance.Services.CustomerService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin("*")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Customer> create(@RequestBody Customer customer) {
        return ResponseEntity.ok(customerService.create(customer));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<Customer>> getAll() {
        return ResponseEntity.ok(customerService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Customer> update(@PathVariable Long id, @RequestBody Customer customer) {
        return ResponseEntity.ok(customerService.update(id, customer));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.ok("Customer deleted successfully");
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Customer> activate(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.setActive(id, true));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Customer> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.setActive(id, false));
    }

    @PutMapping("/{id}/assign-agent")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Customer> assignAgent(@PathVariable Long id, @RequestParam(required = false) Long agentId) {
        return ResponseEntity.ok(customerService.assignAgent(id, agentId));
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> changePassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        customerService.changePassword(id, body.get("currentPassword"), body.get("newPassword"));
        return ResponseEntity.ok("Password changed successfully");
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Page<Customer>> search(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(customerService.search(keyword, page, size));
    }

    @GetMapping("/me")
    public ResponseEntity<Customer> getMe() {
        return ResponseEntity.ok(customerService.getMe());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Customer> updateMe(@RequestBody Customer customer) {
        return ResponseEntity.ok(customerService.updateMe(customer));
    }
}
