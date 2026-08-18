package com.speakhaven.dto;

import java.util.UUID;

public record TimetableEntryResponse(
        UUID subjectId,
        String subjectName,
        UUID teacherId,
        String teacherName,
        String startTime,
        String endTime) {
}