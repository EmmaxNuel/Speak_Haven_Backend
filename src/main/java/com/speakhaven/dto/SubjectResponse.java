package com.speakhaven.dto;

import java.util.UUID;

public record SubjectResponse(
        UUID id,
        String subjectName) {
}