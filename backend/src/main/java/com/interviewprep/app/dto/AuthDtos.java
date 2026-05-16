package com.interviewprep.app.dto;

import com.interviewprep.app.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
    public record RegisterRequest(
            @NotBlank(message = "Name is required")
            String name,
            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,
            @NotBlank(message = "Password is required")
            String password
    ) {}
    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,
            @NotBlank(message = "Password is required")
            String password
    ) {}
    public record AuthResponse(String token, Long userId, String name, String email, Role role) {}
}
