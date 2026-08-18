package com.speakhaven.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record UpdateGradeMaxRequest(
        @NotNull UUID gradeSheetId,
        @NotNull @Positive Float testMax,
        @NotNull @Positive Float examMax) {
}