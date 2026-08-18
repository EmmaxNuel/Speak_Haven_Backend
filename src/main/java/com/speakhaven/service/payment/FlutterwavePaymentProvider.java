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

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Flutterwave integration. Webhooks are verified by comparing the verif-hash
 * header against the secret hash configured in the Flutterwave dashboard.
 */
@Component
public class FlutterwavePaymentProvider implements PaymentProvider {

    private static final Logger log = LoggerFactory.getLogger(FlutterwavePaymentProvider.class);
    private static final String NAME = "FLUTTERWAVE";
    private static final String BASE_URL = "https://api.flutterwave.com/v3";

    private final RestClient restClient;
    private final String secretKey;
    private final String webhookHash;
    private final ObjectMapper objectMapper;

    public FlutterwavePaymentProvider(
            @Value("${app.payments.flutterwave.secret-key:}") String secretKey,
            @Value("${app.payments.flutterwave.webhook-hash:}") String webhookHash,
            ObjectMapper objectMapper) {
        this.secretKey = secretKey;
        this.webhookHash = webhookHash;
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
        Map<String, Object> customer = new LinkedHashMap<>();
        customer.put("email", email == null ? "" : email);
        customer.put("name", "SpeakHaven Parent");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("tx_ref", reference);
        payload.put("amount", amount);
        payload.put("currency", "NGN");
        payload.put("redirect_url", redirectUrl == null || redirectUrl.isBlank() ? "https://speakhaven.local" : redirectUrl);
        payload.put("customer", customer);
        payload.put("customizations", Map.of("title", "SpeakHaven - School Fees"));

        JsonNode response = restClient.post()
                .uri("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(JsonNode.class);

        JsonNode data = response == null ? null : response.path("data");
        String link = data == null ? "" : data.path("link").asText();
        String providerRef = data == null ? "" : data.path("tx_ref").asText();
        if (link.isBlank()) {
            throw new BusinessException("Flutterwave could not initialize the transaction");
        }
        return new CheckoutResponse(null, NAME, providerRef, link);
    }

    @Override
    public boolean verifyTransaction(String reference) {
        if (secretKey.isBlank()) {
            return false;
        }
        try {
            JsonNode response = restClient.get()
                    .uri("/transactions/verify_by_reference?tx_ref={reference}", reference)
                    .retrieve()
                    .body(JsonNode.class);
            return response != null && "successful".equals(response.path("data").path("status").asText());
        } catch (Exception ex) {
            log.warn("Flutterwave verification failed for {}: {}", reference, ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean verifyWebhookSignature(String rawBody, String headerValue) {
        if (webhookHash.isBlank() || headerValue == null || headerValue.isBlank()) {
            return false;
        }
        return java.security.MessageDigest.isEqual(
                headerValue.trim().getBytes(StandardCharsets.UTF_8),
                webhookHash.getBytes(StandardCharsets.UTF_8));
    }

    private void requireConfigured() {
        if (secretKey.isBlank()) {
            throw new BusinessException(
                    "Flutterwave is not configured. Add app.payments.flutterwave.secret-key to application-secrets.properties.");
        }
    }
}