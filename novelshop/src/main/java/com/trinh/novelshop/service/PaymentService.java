package com.trinh.novelshop.service;

import com.trinh.novelshop.dto.request.PaymentWebhookRequest;

public interface PaymentService {

    void handlePaymentWebhook(PaymentWebhookRequest request);
}
