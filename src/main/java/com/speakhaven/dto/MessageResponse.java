package com.speakhaven.dto;

import com.speakhaven.entity.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        UUID senderId,
        String senderName,
        Role senderRole,
        UUID classLevelId,
        String body,
        LocalDateTime sentAt) {
}
