package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AttendanceEntryRequest(
        @NotNull UUID studentId,
        @NotBlank String status) {
}