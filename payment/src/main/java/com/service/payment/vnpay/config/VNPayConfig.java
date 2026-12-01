package com.service.payment.vnpay.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class VNPayConfig {
    @Value("${payment.vnpay.tmn-code:TMNCODE}")
    private String tmnCode;

    @Value("${payment.vnpay.hash-secret:SECRET}")
    private String hashSecret;

    @Value("${payment.vnpay.url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}")
    private String paymentUrl;

    @Value("${payment.vnpay.return-url:http://localhost:8087/payment/api/payment/vnpay/return}")
    private String returnUrl;

    @Value("${payment.vnpay.ipn-url:http://localhost:8087/payment/api/payment/vnpay/ipn}")
    private String ipnUrl;

    @Value("${payment.vnpay.refund-url:https://sandbox.vnpayment.vn/merchant_webapi/api/transaction}")
    private String refundUrl;
}
