package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;

public record SendAnnouncementRequest(
        @NotBlank String body) {
}