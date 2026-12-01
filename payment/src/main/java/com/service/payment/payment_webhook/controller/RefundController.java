package com.service.payment.payment_webhook.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.service.payment.payment_webhook.request.PartialRefundRequest;
import com.service.payment.payment_webhook.service.PaymentWebhookService;
import com.service.payment.repsonse.ApiResponse;
import com.service.payment.vnpay.dto.RefundResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payment/refund")
public class RefundController {
    private final PaymentWebhookService paymentWebhookService;

    @PostMapping("/full")
    public ResponseEntity<?> refundFull(@RequestParam Long invoiceId,
            @RequestParam(required = false, defaultValue = "") String reason,
            HttpServletRequest httpRequest) {
        try {
            RefundResponse response = paymentWebhookService.refundFull(invoiceId, reason,
                    httpRequest.getRemoteAddr());
            return ResponseEntity.ok(ApiResponse.<RefundResponse>builder()
                    .body(response)
                    .message(response.getMessage())
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<RefundResponse>builder()
                    .body(RefundResponse.builder().success(false).message(e.getMessage()).build())
                    .message(e.getMessage())
                    .build());
        }
    }

    @PostMapping("/partial")
    public ResponseEntity<?> refundPartial(@RequestBody PartialRefundRequest request,
            HttpServletRequest httpRequest) {
        try {
            RefundResponse response = paymentWebhookService.refundPartial(
                    request.getInvoiceId(), request.getOrderId(), request.getAmount(), request.getReason(),
                    httpRequest.getRemoteAddr());
            return ResponseEntity.ok(ApiResponse.<RefundResponse>builder()
                    .body(response)
                    .message(response.getMessage())
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.<RefundResponse>builder()
                    .body(RefundResponse.builder().success(false).message(e.getMessage()).build())
                    .message(e.getMessage())
                    .build());
        }
    }
}
