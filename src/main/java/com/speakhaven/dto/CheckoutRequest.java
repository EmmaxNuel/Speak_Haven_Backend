package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CheckoutRequest(
        @NotNull UUID feeRecordId,
        @NotBlank String provider,
        String email,
        String redirectUrl) {
}