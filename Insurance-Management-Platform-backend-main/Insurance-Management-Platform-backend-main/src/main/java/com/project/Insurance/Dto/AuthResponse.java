package com.project.Insurance.Dto;

public record AuthResponse(
        String token,
        Long userId,
        String name,
        String role
) {
}