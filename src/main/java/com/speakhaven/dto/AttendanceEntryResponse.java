package com.speakhaven.dto;

import java.util.UUID;

public record AttendanceEntryResponse(
        UUID studentId,
        String studentName,
        String status) {
}