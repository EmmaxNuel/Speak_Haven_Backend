package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GradeEntryRequest(
        @NotNull UUID studentId,
        @NotNull UUID subjectId,
        Float testScore,
        Float examScore,
        @NotBlank String semester,
        @NotBlank String academicYear,
        String teacherComment) {
}