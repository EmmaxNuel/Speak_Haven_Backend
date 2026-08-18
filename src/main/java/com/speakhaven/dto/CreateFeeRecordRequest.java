package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record CreateFeeRecordRequest(
        @NotNull UUID studentId,
        @NotBlank String term,
        @NotNull @Positive Float amountDue) {
}