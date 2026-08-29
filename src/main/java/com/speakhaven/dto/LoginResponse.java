package com.speakhaven.dto;

import java.util.UUID;

public record LoginResponse(
        UUID id,
        String role,
        String name,
        String token,
        String registrationNumber) {
}