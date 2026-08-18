package com.speakhaven.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MarkAttendanceRequest(
        @NotNull UUID classLevelId,
        @NotNull LocalDate date,
        @Valid List<AttendanceEntryRequest> entries) {
}