package com.example.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @Email @NotBlank String email,

    // Password contains at least one uppercase letter, one lowercase letter, one digit, and one special character
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$")
    @NotBlank String password,

    @Pattern(regexp = "^[a-zA-Z]+$") @Size(min = 3, max = 15)
    @NotBlank String fullName
) {}
