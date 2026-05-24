package com.example.secureapi.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Full name is required") String fullName,

        @Email(message = "Email is invalid") @NotBlank(message = "Email is required") String email,

        @Size(min = 6, message = "Password must be at least 6 characters") @NotBlank(message = "Password is required") String password) {
}