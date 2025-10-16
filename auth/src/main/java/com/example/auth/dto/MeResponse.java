package com.example.auth.dto;

import java.util.Set;

public record MeResponse(
        Long id,
        String email,
        String fullName,
        Set<String> roles
) {}
