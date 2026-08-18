package com.speakhaven.dto;

import java.util.UUID;

public record ClassLevelResponse(
        UUID id,
        String name,
        UUID teacherId,
        String teacherName,
        int studentCount) {
}