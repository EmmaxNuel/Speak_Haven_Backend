package com.speakhaven.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateTimeTableRequest(
        @NotNull UUID classLevelId,
        @Valid List<TimetableEntryRequest> entries) {
}