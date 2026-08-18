package com.speakhaven.dto;

import java.time.LocalDate;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID studentId,
        Float amount,
        LocalDate date,
        String term,
        String provider,
        String providerReference,
        UUID recordedById) {
}