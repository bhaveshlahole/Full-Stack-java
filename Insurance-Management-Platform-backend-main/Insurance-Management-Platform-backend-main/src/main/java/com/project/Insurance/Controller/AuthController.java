package com.project.Insurance.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import com.project.Insurance.Dto.AuthResponse;
import com.project.Insurance.Dto.LoginRequest;
import com.project.Insurance.Dto.RegisterRequest;
import com.project.Insurance.Services.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "https://insurance-management-platform-front.vercel.app")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @PutMapping("/password")
    public ResponseEntity<String> changePassword(@RequestBody Map<String, String> body) {
        authService.changePassword(body.get("currentPassword"), body.get("newPassword"));
        return ResponseEntity.ok("Password changed successfully");
    }
}
