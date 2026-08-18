package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateTeacherRequest(
        @NotBlank String teacherName,
        @NotBlank @Size(min = 8) String password,
        String email,
        UUID classLevelId) {
}