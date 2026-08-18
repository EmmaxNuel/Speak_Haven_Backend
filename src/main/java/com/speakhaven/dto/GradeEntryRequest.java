package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record GradeEntryRequest(
        @NotNull UUID studentId,
        @NotNull UUID subjectId,
        Float testScore,
        Float examScore,
        @Positive Float testMax,
        @Positive Float examMax,
        @NotBlank String semester,
        @NotBlank String academicYear,
        String teacherComment) {
}