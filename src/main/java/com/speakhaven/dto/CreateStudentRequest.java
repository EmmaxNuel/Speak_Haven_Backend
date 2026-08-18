package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CreateStudentRequest(
        @NotBlank String studentName,
        @NotBlank @Size(min = 8) String password,
        String email,
        LocalDate dateOfBirth,
        LocalDate enrollmentDate,
        UUID parentId,
        UUID classLevelId) {
}