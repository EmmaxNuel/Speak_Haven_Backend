package com.speakhaven.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddStudentToClassGroupRequest(
        @NotNull UUID classLevelId) {
}