package com.speakhaven.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.speakhaven.dto.CheckoutRequest;
import com.speakhaven.dto.CheckoutResponse;
import com.speakhaven.entity.FeeRecord;
import com.speakhaven.entity.Payment;
import com.speakhaven.entity.PaymentAttempt;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.User;
import com.speakhaven.exception.BusinessException;
import com.speakhaven.repository.PaymentAttemptRepository;
import com.speakhaven.repository.PaymentRepository;
import com.speakhaven.service.payment.PaymentProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Provider-agnostic payment flow. A parent picks a child's fee record and a
 * provider; we track a PaymentAttempt, redirect to the provider's hosted
 * checkout, and only create a Payment row when a verified webhook confirms
 * success.
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final Map<String, PaymentProvider> providers;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final PaymentRepository paymentRepository;
    private final FeeService feeService;
    private final StudentAccessGuard accessGuard;
    private final UserService userService;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;

    public PaymentService(List<PaymentProvider> providerList,
                          PaymentAttemptRepository paymentAttemptRepository,
                          PaymentRepository paymentRepository,
                          FeeService feeService,
                          StudentAccessGuard accessGuard,
                          UserService userService,
                          EmailService emailService,
                          ObjectMapper objectMapper) {
        this.providers = providerList.stream()
                .collect(Collectors.toMap(p -> p.name().toUpperCase(), Function.identity()));
        this.paymentAttemptRepository = paymentAttemptRepository;
        this.paymentRepository = paymentRepository;
        this.feeService = feeService;
        this.accessGuard = accessGuard;
        this.userService = userService;
        this.emailService = emailService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public CheckoutResponse checkout(CheckoutRequest request) {
        User user = userService.currentUser();
        FeeRecord feeRecord = feeService.getForCheckout(request.feeRecordId());
        accessGuard.verify(user, feeRecord.getStudent().getId());

        PaymentProvider provider = providers.get(request.provider().trim().toUpperCase());
        if (provider == null) {
            throw new BusinessException("Unknown payment provider: " + request.provider());
        }

        String reference = generateReference(provider.name());
        PaymentAttempt attempt = new PaymentAttempt();
        attempt.setStudent(feeRecord.getStudent());
        attempt.setAmount(feeRecord.getAmountDue());
        attempt.setTerm(feeRecord.getTerm());
        attempt.setProvider(provider.name());
        attempt.setReference(reference);
        attempt.setEmail(request.email());
        paymentAttemptRepository.save(attempt);

        CheckoutResponse response = provider.initializeTransaction(
                feeRecord.getStudent().getId(), feeRecord.getAmountDue(), request.email(),
                reference, request.redirectUrl());

        return new CheckoutResponse(attempt.getId(), provider.name(), response.reference(), response.checkoutUrl());
    }

    @Transactional
    public void handleWebhook(String providerName, String rawBody, String signatureHeader, boolean signatureValid) {
        if (!signatureValid) {
            throw new BusinessException("Webhook signature verification failed", HttpStatus.UNAUTHORIZED);
        }
        try {
            JsonNode root = objectMapper.readTree(rawBody);
            JsonNode referenceNode = findReference(providerName, root);
            if (referenceNode == null || referenceNode.isMissingNode() || referenceNode.asText().isBlank()) {
                log.warn("Webhook from {} had no reference", providerName);
                return;
            }
            confirmPayment(referenceNode.asText(), providerName);
        } catch (Exception ex) {
            log.warn("Failed to process {} webhook: {}", providerName, ex.getMessage());
            throw new BusinessException("Invalid webhook payload", HttpStatus.BAD_REQUEST);
        }
    }

    private JsonNode findReference(String providerName, JsonNode root) {
        if ("PAYSTACK".equalsIgnoreCase(providerName)) {
            return root.path("data").path("reference");
        }
        return root.path("data").path("tx_ref");
    }

    @Transactional
    public void confirmPayment(String reference, String providerName) {
        PaymentAttempt attempt = paymentAttemptRepository.findByReference(reference).orElse(null);
        if (attempt == null) {
            log.warn("No pending attempt found for reference {}", reference);
            return;
        }
        if (attempt.getStatus() == PaymentAttempt.Status.SUCCESSFUL) {
            return;
        }

        PaymentProvider provider = providers.get(attempt.getProvider());
        boolean confirmed = provider != null && provider.verifyTransaction(reference);
        if (!confirmed) {
            attempt.setStatus(PaymentAttempt.Status.FAILED);
            attempt.setUpdatedAt(LocalDateTime.now());
            paymentAttemptRepository.save(attempt);
            log.warn("Provider did not confirm payment for reference {}", reference);
            return;
        }

        if (paymentRepository.existsByProviderReference(reference)) {
            attempt.setStatus(PaymentAttempt.Status.SUCCESSFUL);
            attempt.setUpdatedAt(LocalDateTime.now());
            paymentAttemptRepository.save(attempt);
            return;
        }

        Payment payment = new Payment();
        payment.setStudent(attempt.getStudent());
        payment.setAmount(attempt.getAmount());
        payment.setTerm(attempt.getTerm());
        payment.setDate(LocalDate.now());
        payment.setProvider(attempt.getProvider());
        payment.setProviderReference(reference);
        payment.setRecordedBy(null);
        paymentRepository.save(payment);

        attempt.setStatus(PaymentAttempt.Status.SUCCESSFUL);
        attempt.setUpdatedAt(LocalDateTime.now());
        paymentAttemptRepository.save(attempt);

        Float balance = feeService.balance(attempt.getStudent().getId(), attempt.getTerm());
        emailService.sendPaymentReceipt(attempt.getEmail(), attempt.getStudent().getStudentName(),
                attempt.getTerm(), attempt.getAmount(), LocalDate.now(), balance);
    }

    private String generateReference(String provider) {
        return provider.substring(0, 3) + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }
}