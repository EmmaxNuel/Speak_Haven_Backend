package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TimetableEntryRequest(
        @NotNull UUID subjectId,
        @NotNull UUID teacherId,
        @NotBlank String startTime,
        @NotBlank String endTime) {
}