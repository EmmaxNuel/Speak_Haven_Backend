package com.speakhaven.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AnnouncementResponse(
        UUID id,
        String body,
        LocalDateTime postedAt,
        UUID authorId) {
}