package com.project.Insurance.Controller;
import com.project.Insurance.Dto.CreateEmployeeRequest;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin("*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<User>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(
            @PathVariable Long id,
            @RequestBody User user) {
        return ResponseEntity.ok(userService.update(id, user));
    }

    // ---- Employee management (Admin only) ----

    @GetMapping("/employees")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getEmployees() {
        return ResponseEntity.ok(userService.getAllEmployees());
    }

    @PostMapping("/employees")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createEmployee(request));
    }

    @PutMapping("/employees/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> activateEmployee(@PathVariable Long id) {
        return ResponseEntity.ok(userService.setEmployeeActive(id, true));
    }

    @PutMapping("/employees/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> deactivateEmployee(@PathVariable Long id) {
        return ResponseEntity.ok(userService.setEmployeeActive(id, false));
    }

    @PutMapping("/employees/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> changeRole(
            @PathVariable Long id,
            @RequestParam String role) {

        return ResponseEntity.ok(
                userService.changeEmployeeRole(id, role)
        );
    }
}