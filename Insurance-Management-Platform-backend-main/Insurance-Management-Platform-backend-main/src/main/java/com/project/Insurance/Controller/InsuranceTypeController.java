package com.project.Insurance.Controller;

import com.project.Insurance.Entity.InsuranceType;
import com.project.Insurance.Services.InsuranceTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insurance-types")
@CrossOrigin("*")
public class InsuranceTypeController {

    private final InsuranceTypeService service;

    public InsuranceTypeController(InsuranceTypeService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsuranceType> create(@RequestBody InsuranceType type) {
        return ResponseEntity.ok(service.create(type));
    }

    @GetMapping
    public ResponseEntity<List<InsuranceType>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InsuranceType> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsuranceType> update(@PathVariable Long id, @RequestBody InsuranceType type) {
        return ResponseEntity.ok(service.update(id, type));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Insurance type deactivated successfully");
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsuranceType> activate(@PathVariable Long id) {
        return ResponseEntity.ok(service.setActive(id, true));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsuranceType> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(service.setActive(id, false));
    }
}
