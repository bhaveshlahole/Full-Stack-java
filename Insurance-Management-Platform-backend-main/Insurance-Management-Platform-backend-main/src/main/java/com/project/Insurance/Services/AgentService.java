package com.project.Insurance.Services;

import com.project.Insurance.Dto.CreateEmployeeRequest;
import com.project.Insurance.Entity.Commission;
import com.project.Insurance.Entity.Customer;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Repository.CommissionRepository;
import com.project.Insurance.Repository.CustomerRepository;
import com.project.Insurance.Repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service

public class AgentService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final CommissionRepository commissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService logService;

    public AgentService(UserRepository userRepository, CustomerRepository customerRepository,
                        CommissionRepository commissionRepository, PasswordEncoder passwordEncoder,
                        ActivityLogService logService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.commissionRepository = commissionRepository;
        this.passwordEncoder = passwordEncoder;
        this.logService = logService;
    }

    public User registerAgent(CreateEmployeeRequest request, User admin) {
        if (userRepository.findByEmail(request.email()).isPresent())
            throw new IllegalArgumentException("Email already registered");

        User agent = new User();
        agent.setName(request.name());
        agent.setEmail(request.email());
        agent.setPasswordHash(passwordEncoder.encode(request.password()));
        agent.setRole(Role.AGENT);
        agent.setActive(true);
        User saved = userRepository.save(agent);
        logService.log(admin, "REGISTER_AGENT", "Registered agent: " + saved.getName());
        return saved;
    }

    public List<User> getAllAgents() {
        return userRepository.findByRole(Role.AGENT);
    }

    public User getAgent(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
        if (user.getRole() != Role.AGENT) throw new RuntimeException("User is not an agent");
        return user;
    }

    public User updateAgent(Long id, User updates) {
        User agent = getAgent(id);
        if (updates.getName() != null) agent.setName(updates.getName());
        if (updates.getEmail() != null) agent.setEmail(updates.getEmail());
        return userRepository.save(agent);
    }

    public void deleteAgent(Long id) {
        User agent = getAgent(id);
        agent.setActive(false);
        userRepository.save(agent);
    }

    public User setAgentActive(Long id, boolean active) {
        User agent = getAgent(id);
        agent.setActive(active);
        return userRepository.save(agent);
    }

    public List<Customer> getAssignedCustomers(Long agentId) {
        return customerRepository.findByAssignedAgentId(agentId);
    }

    public void assignCustomer(Long agentId, Long customerId, User admin) {
        User agent = getAgent(agentId);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.setAssignedAgent(agent);
        customerRepository.save(customer);
        logService.log(admin, "ASSIGN_CUSTOMER", "Assigned customer " + customer.getFullName() + " to agent " + agent.getName());
    }

    public List<Commission> getAgentCommission(Long agentId) {
        return commissionRepository.findByAgentId(agentId);
    }

    public BigDecimal getTotalCommission(Long agentId) {
        return commissionRepository.findByAgentId(agentId).stream()
                .map(Commission::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public User updateProfile(Long agentId, String name, String phone, String address) {
        User agent = getAgent(agentId);
        if (name != null && !name.trim().isEmpty()) agent.setName(name);
        if (phone != null) agent.setPhone(phone);
        if (address != null) agent.setAddress(address);
        return userRepository.save(agent);
    }

    public void changePassword(Long agentId, String newPassword) {
        User agent = getAgent(agentId);
        agent.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(agent);
    }

    public List<User> searchAgents(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllAgents();
        }
        return userRepository.findByNameContainingIgnoreCaseAndRole(keyword, Role.AGENT);
    }

    public Map<String, Object> getAgentPerformance(Long agentId) {
        User agent = getAgent(agentId);
        Map<String, Object> perf = new LinkedHashMap<>();
        perf.put("agentId", agent.getId());
        perf.put("agentName", agent.getName());
        perf.put("assignedCustomers", customerRepository.findByAssignedAgentId(agentId).size());
        perf.put("policiesSold", commissionRepository.findByAgentId(agentId).size());
        perf.put("totalCommission", getTotalCommission(agentId));
        return perf;
    }
}
