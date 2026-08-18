package com.speakhaven.service.payment;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.speakhaven.dto.CheckoutResponse;
import com.speakhaven.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Paystack integration. Amounts are sent in kobo (naira * 100). Webhooks are
 * signed with HMAC-SHA512 over the raw request body using the secret key.
 */
@Component
public class PaystackPaymentProvider implements PaymentProvider {

    private static final Logger log = LoggerFactory.getLogger(PaystackPaymentProvider.class);
    private static final String NAME = "PAYSTACK";
    private static final String BASE_URL = "https://api.paystack.co";

    private final RestClient restClient;
    private final String secretKey;
    private final ObjectMapper objectMapper;

    public PaystackPaymentProvider(@Value("${app.payments.paystack.secret-key:}") String secretKey,
                                   ObjectMapper objectMapper) {
        this.secretKey = secretKey;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + secretKey)
                .build();
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public CheckoutResponse initializeTransaction(UUID studentId, Float amount, String email,
                                                  String reference, String redirectUrl) {
        requireConfigured();
        if (email == null || email.isBlank()) {
            throw new BusinessException("An email address is required to pay with Paystack");
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("email", email);
        payload.put("amount", Math.round(amount * 100));
        payload.put("currency", "NGN");
        payload.put("reference", reference);
        if (redirectUrl != null && !redirectUrl.isBlank()) {
            payload.put("callback_url", redirectUrl);
        }

        JsonNode response = restClient.post()
                .uri("/transaction/initialize")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(JsonNode.class);

        JsonNode data = response == null ? null : response.path("data");
        String authUrl = data == null ? "" : data.path("authorization_url").asText();
        String providerRef = data == null ? "" : data.path("reference").asText();
        if (authUrl.isBlank()) {
            throw new BusinessException("Paystack could not initialize the transaction");
        }
        return new CheckoutResponse(null, NAME, providerRef, authUrl);
    }

    @Override
    public boolean verifyTransaction(String reference) {
        if (secretKey.isBlank()) {
            return false;
        }
        try {
            JsonNode response = restClient.get()
                    .uri("/transaction/verify/{reference}", reference)
                    .retrieve()
                    .body(JsonNode.class);
            return response != null && "success".equals(response.path("data").path("status").asText());
        } catch (Exception ex) {
            log.warn("Paystack verification failed for {}: {}", reference, ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean verifyWebhookSignature(String rawBody, String headerValue) {
        if (secretKey.isBlank() || headerValue == null || headerValue.isBlank()) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            String expected = HexFormat.of().formatHex(mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8)));
            return java.security.MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    headerValue.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            log.warn("Paystack signature verification failed: {}", ex.getMessage());
            return false;
        }
    }

    private void requireConfigured() {
        if (secretKey.isBlank()) {
            throw new BusinessException(
                    "Paystack is not configured. Add app.payments.paystack.secret-key to application-secrets.properties.");
        }
    }
}