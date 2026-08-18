package com.speakhaven.dto;

import java.util.UUID;

public record TeacherResponse(
        UUID id,
        String teacherName,
        UUID classLevelId,
        String className) {
}