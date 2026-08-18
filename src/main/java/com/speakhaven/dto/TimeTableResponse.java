package com.speakhaven.dto;

import java.util.List;
import java.util.UUID;

public record TimeTableResponse(
        UUID id,
        UUID classLevelId,
        String className,
        List<TimetableEntryResponse> entries) {
}