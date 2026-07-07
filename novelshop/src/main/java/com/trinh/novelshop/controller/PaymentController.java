package com.trinh.novelshop.controller;

import com.trinh.novelshop.dto.request.PaymentWebhookRequest;
import com.trinh.novelshop.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * POST /api/v1/payments/webhook
     * Receive payment status updates from third-party payment gateways (IPN).
     */
    @PostMapping("/webhook")
    public ResponseEntity<Void> handlePaymentWebhook(@Valid @RequestBody PaymentWebhookRequest request) {
        paymentService.handlePaymentWebhook(request);
        return ResponseEntity.ok().build();
    }
}
