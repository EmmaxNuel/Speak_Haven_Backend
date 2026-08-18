package com.speakhaven.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        UUID senderId,
        UUID classLevelId,
        String body,
        LocalDateTime sentAt) {
}