package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Shared login request for <b>every</b> role.
 * <p>
 * All four roles sign in with a human-readable {@code loginId} instead of the
 * raw UUID: Admin {@code ADM0001}, Teacher {@code TCH0001}, Parent
 * {@code PAR0001} and Student {@code SPK...} (registration number). The id is
 * resolved to the real User id downstream, so nothing else in the system needs
 * to know which role was used.
 */
public record LoginRequest(
        @NotBlank(message = "Login id is required") String loginId,
        @NotBlank(message = "Password is required") String password) {
}
