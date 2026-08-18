package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateClassGroupRequest(
        @NotBlank String name) {
}