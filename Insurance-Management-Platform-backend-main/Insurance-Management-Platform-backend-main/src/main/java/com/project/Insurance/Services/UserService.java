package com.project.Insurance.Services;

import com.project.Insurance.Dto.CreateEmployeeRequest;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Repository.UserRepository;
import com.project.Insurance.Security.AccessService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AccessService accessService;
    private final AuditActivityService auditActivityService;

    public UserService(
            UserRepository repository,
            PasswordEncoder passwordEncoder,
            AccessService accessService,
            AuditActivityService auditActivityService) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.accessService = accessService;
        this.auditActivityService = auditActivityService;
    }

    public List<User> getAll() {
        return repository.findAll();
    }

    public User getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User update(Long id, User user) {
        User oldUser = getById(id);

        oldUser.setName(user.getName());
        oldUser.setEmail(user.getEmail());

        return repository.save(oldUser);
    }

    // ---- Employee management (Admin only) ----

    public List<User> getAllEmployees() {
        return repository.findByRoleNot(Role.CUSTOMER);
    }

    public User createEmployee(CreateEmployeeRequest request) {
        if (repository.findByEmail(request.email()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        Role role;
        try {
            role = Role.valueOf(request.role().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Role must be ADMIN or AGENT"
            );
        }

        if (role == Role.CUSTOMER) {
            throw new IllegalArgumentException(
                    "Use /api/auth/register for customer signup"
            );
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setActive(true);

        User saved = repository.save(user);

        auditActivityService.record(
                accessService.getCurrentUser(),
                "EMPLOYEE_CREATED",
                "USER",
                saved.getId(),
                "Created " + role + " account for " + saved.getEmail()
        );

        return saved;
    }

    public User setEmployeeActive(Long id, boolean active) {
        User user = getById(id);

        if (user.getRole() == Role.CUSTOMER) {
            throw new IllegalArgumentException(
                    "This endpoint only manages employee accounts"
            );
        }

        user.setActive(active);
        User saved = repository.save(user);

        auditActivityService.record(
                accessService.getCurrentUser(),
                active ? "EMPLOYEE_ACTIVATED" : "EMPLOYEE_DEACTIVATED",
                "USER",
                saved.getId(),
                (active ? "Activated " : "Deactivated ") + saved.getEmail()
        );

        return saved;
    }

    public User changeEmployeeRole(Long id, String newRole) {
        User user = getById(id);

        Role role;
        try {
            role = Role.valueOf(newRole.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Role must be ADMIN, AGENT, or CUSTOMER"
            );
        }

        user.setRole(role);
        User saved = repository.save(user);

        auditActivityService.record(
                accessService.getCurrentUser(),
                "EMPLOYEE_ROLE_CHANGED",
                "USER",
                saved.getId(),
                "Role changed to " + role + " for " + saved.getEmail()
        );

        return saved;
    }
}