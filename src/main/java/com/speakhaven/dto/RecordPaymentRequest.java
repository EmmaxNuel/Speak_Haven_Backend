package com.speakhaven.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record RecordPaymentRequest(
        @NotNull UUID studentId,
        @NotNull @Positive Float amount,
        @NotNull String term) {
}