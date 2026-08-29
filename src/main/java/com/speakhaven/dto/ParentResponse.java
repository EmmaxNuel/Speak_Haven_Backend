package com.speakhaven.dto;

import java.util.List;
import java.util.UUID;

public record ParentResponse(
        UUID id,
        String parentId,
        List<StudentResponse> children) {
}