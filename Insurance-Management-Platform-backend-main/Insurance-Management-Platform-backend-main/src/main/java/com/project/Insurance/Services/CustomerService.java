package com.project.Insurance.Services;

import com.project.Insurance.Dto.CreateEmployeeRequest;
import com.project.Insurance.Entity.Customer;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Repository.CustomerRepository;
import com.project.Insurance.Repository.UserRepository;
import com.project.Insurance.Security.AccessService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository repository;
    private final UserRepository userRepository;
    private final AccessService accessService;
    private final ActivityLogService logService;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository repository, UserRepository userRepository,
                           AccessService accessService, ActivityLogService logService,
                           PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.accessService = accessService;
        this.logService = logService;
        this.passwordEncoder = passwordEncoder;
    }

    public Customer create(Customer customer) {
        customer.setId(null);
        customer.setActive(true);
        User current = accessService.getCurrentUser();
        if (current.getRole() == Role.AGENT) {
            customer.setAssignedAgent(current);
            logService.log(current, "CREATE_CUSTOMER",
                    "Created customer " + customer.getFullName() + " and auto-assigned to agent");
        }
        return repository.save(customer);
    }

    public List<Customer> getAll() {
        return repository.findAll().stream()
                .filter(CustomerService::isRealCustomer)
                .toList();
    }

    private static boolean isRealCustomer(Customer customer) {
        return customer.getUser() == null || customer.getUser().getRole() == Role.CUSTOMER;
    }

    public Customer getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
    }

    public Customer update(Long id, Customer customer) {
        Customer existing = getById(id);
        existing.setFullName(customer.getFullName());
        existing.setDob(customer.getDob());
        existing.setPhone(customer.getPhone());
        existing.setAddress(customer.getAddress());
        return repository.save(existing);
    }

    public void delete(Long id) {
        Customer customer = getById(id);
        customer.setActive(false);
        if (customer.getUser() != null) {
            customer.getUser().setActive(false);
            userRepository.save(customer.getUser());
        }
        logService.log(accessService.getCurrentUser(), "DELETE_CUSTOMER",
                "Deleted (deactivated) customer: " + customer.getFullName());
        repository.save(customer);
    }

    public Customer setActive(Long id, boolean active) {
        Customer customer = getById(id);
        customer.setActive(active);
        if (customer.getUser() != null) {
            customer.getUser().setActive(active);
            userRepository.save(customer.getUser());
        }
        logService.log(accessService.getCurrentUser(), active ? "ACTIVATE_CUSTOMER" : "DEACTIVATE_CUSTOMER",
                "Customer: " + customer.getFullName());
        return repository.save(customer);
    }

    public Customer assignAgent(Long customerId, Long agentId) {
        Customer customer = getById(customerId);
        User agent = null;
        if (agentId != null) {
            agent = new User();
            agent.setId(agentId);
        }
        customer.setAssignedAgent(agent);
        logService.log(accessService.getCurrentUser(), "ASSIGN_AGENT",
                "Assigned agent to customer: " + customer.getFullName());
        return repository.save(customer);
    }

    public Page<Customer> search(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Customer> result;
        if (keyword == null || keyword.trim().isEmpty()) {
            result = repository.findAll(pageable);
        } else {
            result = repository.findByFullNameContainingIgnoreCase(keyword, pageable);
        }
        List<Customer> filtered = result.getContent().stream()
                .filter(CustomerService::isRealCustomer)
                .toList();
        return new org.springframework.data.domain.PageImpl<>(filtered, pageable, filtered.size());
    }

    public Customer getMe() {
        User currentUser = accessService.getCurrentUser();
        return repository.findByUserId(currentUser.getId()).orElseThrow(() ->
                new RuntimeException("No customer profile is linked to this account. Please contact support."));
    }

    public Customer updateMe(Customer customer) {
        Customer me = getMe();
        if (customer.getFullName() != null && !customer.getFullName().trim().isEmpty()) {
            me.setFullName(customer.getFullName());
        }
        if (customer.getPhone() != null) me.setPhone(customer.getPhone());
        if (customer.getAddress() != null) me.setAddress(customer.getAddress());
        if (customer.getDob() != null) me.setDob(customer.getDob());
        Customer saved = repository.save(me);
        if (me.getUser() != null) {
            me.getUser().setName(me.getFullName());
            userRepository.save(me.getUser());
        }
        return saved;
    }

    public void changePassword(Long customerId, String currentPassword, String newPassword) {
        Customer customer = getById(customerId);
        User user = customer.getUser();
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        logService.log(accessService.getCurrentUser(), "CHANGE_PASSWORD", "Customer changed password: " + customer.getFullName());
    }
}
