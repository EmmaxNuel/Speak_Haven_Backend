package com.speakhaven.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateParentRequest(
        @NotBlank @Size(min = 8) String password,
        String email) {
}