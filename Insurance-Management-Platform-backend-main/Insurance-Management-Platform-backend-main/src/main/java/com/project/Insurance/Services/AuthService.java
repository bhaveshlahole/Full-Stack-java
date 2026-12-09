package com.project.Insurance.Services;

import com.project.Insurance.Dto.AuthResponse;
import com.project.Insurance.Dto.LoginRequest;
import com.project.Insurance.Dto.RegisterRequest;
import com.project.Insurance.Entity.Customer;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Repository.CustomerRepository;
import com.project.Insurance.Repository.UserRepository;
import com.project.Insurance.Security.AccessService;
import com.project.Insurance.Security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AccessService accessService;

    public AuthService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AccessService accessService) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.accessService = accessService;
    }

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();

        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        // Public registration always creates CUSTOMER.
        user.setRole(Role.CUSTOMER);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        // Every CUSTOMER account needs a linked Customer row, or
        // /customers/me (and the policy-request flow that depends on it)
        // has nothing to resolve.
        Customer customer = new Customer();
        customer.setUser(savedUser);
        customer.setFullName(savedUser.getName());
        customerRepository.save(customer);

        return createResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return createResponse(user);
    }

    public void changePassword(String currentPassword, String newPassword) {
        User user = accessService.getCurrentUser();
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new RuntimeException("Current password is incorrect");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new RuntimeException("New password must be at least 8 characters");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private AuthResponse createResponse(User user) {
        return new AuthResponse(
                jwtService.generateToken(user),
                user.getId(),
                user.getName(),
                user.getRole().name()
        );
    }
}