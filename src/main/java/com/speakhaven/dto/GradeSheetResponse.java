package com.speakhaven.dto;

import java.util.UUID;

public record GradeSheetResponse(
        UUID id,
        UUID studentId,
        String studentName,
        UUID subjectId,
        String subjectName,
        Float testScore,
        Float examScore,
        Float testMax,
        Float examMax,
        Float total,
        String semester,
        String academicYear,
        String teacherComment,
        String principalComment) {
}