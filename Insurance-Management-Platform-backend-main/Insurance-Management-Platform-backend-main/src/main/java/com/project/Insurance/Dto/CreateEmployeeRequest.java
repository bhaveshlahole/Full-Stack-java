package com.project.Insurance.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateEmployeeRequest(

        @NotBlank(message = "Name is required")
        String name,

        @Email(message = "Enter a valid email")
        @NotBlank(message = "Email is required")
        String email,

        @Size(min = 8, message = "Password must contain at least 8 characters")
        String password,

        @NotNull(message = "Role is required")
        String role // "ADMIN" or "AGENT"
) {
}