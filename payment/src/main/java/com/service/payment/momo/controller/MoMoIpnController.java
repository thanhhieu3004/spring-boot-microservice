package com.service.payment.momo.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.payment.momo.dto.MoMoIpnRequest;
import com.service.payment.payment_webhook.service.PaymentWebhookService;

import lombok.RequiredArgsConstructor;

/**
 * IPN callback của MoMo.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/payment/momo")
public class MoMoIpnController {
    private final PaymentWebhookService paymentWebhookService;

    @PostMapping({"/ipn", "/api/payment/momo/ipn"})
    public ResponseEntity<Map<String, Object>> ipn(@RequestBody MoMoIpnRequest request) {
        return ResponseEntity.ok(paymentWebhookService.handleMoMoIpn(request));
    }
}
