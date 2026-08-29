package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

/**
 * Shared login request for <b>every</b> role.
 * <p>
 * Admin, Teacher and Parent sign in with their raw {@code id} (UUID). Student
 * signs in with a human-readable {@code registrationNumber} (e.g. {@code
 * SPK20260001}) instead of the UUID — purely a login-time lookup convenience.
 * Both paths resolve to the same real User id downstream, so nothing else in
 * the system needs to know which one was used.
 */
public record LoginRequest(
        UUID id,
        @NotBlank(message = "Password is required") String password,
        String registrationNumber) {
}
