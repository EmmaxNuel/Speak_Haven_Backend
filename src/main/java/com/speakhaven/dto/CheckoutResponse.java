package com.speakhaven.dto;

import java.util.UUID;

public record CheckoutResponse(
        UUID paymentAttemptId,
        String provider,
        String reference,
        String checkoutUrl) {
}