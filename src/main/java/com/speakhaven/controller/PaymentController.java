package com.speakhaven.controller;

import com.speakhaven.dto.CheckoutRequest;
import com.speakhaven.dto.CheckoutResponse;
import com.speakhaven.service.PaymentService;
import com.speakhaven.service.payment.PaystackPaymentProvider;
import com.speakhaven.service.payment.FlutterwavePaymentProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaystackPaymentProvider paystack;
    private final FlutterwavePaymentProvider flutterwave;

    public PaymentController(PaymentService paymentService,
                             PaystackPaymentProvider paystack,
                             FlutterwavePaymentProvider flutterwave) {
        this.paymentService = paymentService;
        this.paystack = paystack;
        this.flutterwave = flutterwave;
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasAnyRole('PARENT','STUDENT')")
    public ResponseEntity<CheckoutResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(paymentService.checkout(request));
    }

    @PostMapping("/webhook/paystack")
    public ResponseEntity<Void> paystackWebhook(@RequestBody String rawBody,
                                                @RequestHeader(value = "x-paystack-signature", required = false) String signature) {
        boolean valid = paystack.verifyWebhookSignature(rawBody, signature);
        paymentService.handleWebhook("PAYSTACK", rawBody, signature, valid);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/webhook/flutterwave")
    public ResponseEntity<Void> flutterwaveWebhook(@RequestBody String rawBody,
                                                   @RequestHeader(value = "verif-hash", required = false) String verifHash) {
        boolean valid = flutterwave.verifyWebhookSignature(rawBody, verifHash);
        paymentService.handleWebhook("FLUTTERWAVE", rawBody, verifHash, valid);
        return ResponseEntity.ok().build();
    }
}