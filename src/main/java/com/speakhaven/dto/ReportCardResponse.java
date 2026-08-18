package com.speakhaven.dto;

import java.util.List;
import java.util.UUID;

public record ReportCardResponse(
        UUID studentId,
        String studentName,
        String className,
        String semester,
        String academicYear,
        Float totalAverage,
        Float totalObtainable,
        List<GradeSheetResponse> grades) {
}