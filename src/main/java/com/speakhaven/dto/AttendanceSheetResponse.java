package com.speakhaven.dto;

import java.util.List;
import java.util.UUID;

public record AttendanceSheetResponse(
        UUID id,
        UUID classLevelId,
        String className,
        java.time.LocalDate date,
        List<AttendanceEntryResponse> entries) {
}