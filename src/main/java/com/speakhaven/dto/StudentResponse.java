package com.speakhaven.dto;

import java.time.LocalDate;
import java.util.UUID;

public record StudentResponse(
        UUID id,
        String registrationNumber,
        String studentName,
        LocalDate dateOfBirth,
        LocalDate enrollmentDate,
        UUID classLevelId,
        String className,
        UUID parentId,
        boolean active) {
}