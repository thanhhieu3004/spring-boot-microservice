package com.service.payment.vnpay.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.service.payment.payment_webhook.service.PaymentWebhookService;

import lombok.RequiredArgsConstructor;

/**
 * IPN (server-to-server) của VNPAY. VNPAY gọi endpoint này để xác nhận kết quả.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/payment/vnpay")
public class VNPayIpnController {
    private final PaymentWebhookService paymentWebhookService;

    @GetMapping({"/ipn", "/api/payment/vnpay/ipn"})
    public ResponseEntity<Map<String, String>> ipn(@RequestParam Map<String, String> params) {
        return ResponseEntity.ok(paymentWebhookService.handleVNPayIpn(params));
    }
}
