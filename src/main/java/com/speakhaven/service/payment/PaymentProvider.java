package com.speakhaven.service.payment;

import com.speakhaven.dto.CheckoutResponse;

import java.util.UUID;

/**
 * Abstraction over an online payment provider so the rest of the app stays
 * provider-agnostic. Adding or removing a provider only means adding or
 * removing an implementation of this interface.
 */
public interface PaymentProvider {

    /** Stable identifier persisted on Payment rows, e.g. "PAYSTACK". */
    String name();

    /** Ask the provider to open a hosted checkout for a fee payment. */
    CheckoutResponse initializeTransaction(UUID studentId, Float amount, String email,
                                           String reference, String redirectUrl);

    /** Confirm with the provider whether a reference actually succeeded. */
    boolean verifyTransaction(String reference);

    /**
     * Verify an inbound webhook. Paystack signs the raw body with HMAC-SHA512
     * (headerValue = x-paystack-signature); Flutterwave compares a secret hash
     * (headerValue = verif-hash). Providers differ, hence per-provider logic.
     */
    boolean verifyWebhookSignature(String rawBody, String headerValue);
}