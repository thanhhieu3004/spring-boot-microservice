package com.service.payment.momo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class MoMoConfig {
    @Value("${payment.momo.partner-code:MOMO}")
    private String partnerCode;

    @Value("${payment.momo.access-key:ACCESS_KEY}")
    private String accessKey;

    @Value("${payment.momo.secret-key:SECRET_KEY}")
    private String secretKey;

    @Value("${payment.momo.endpoint:https://test-payment.momo.vn/v2/gateway/api}")
    private String endpoint;

    @Value("${payment.momo.redirect-url:http://localhost:8087/payment/api/payment/momo/return}")
    private String redirectUrl;

    @Value("${payment.momo.ipn-url:http://localhost:8087/payment/api/payment/momo/ipn}")
    private String ipnUrl;

    @Value("${payment.momo.request-type:captureWallet}")
    private String requestType;

    @Value("${payment.momo.refund-endpoint:https://test-payment.momo.vn/v2/gateway/api/refund}")
    private String refundEndpoint;
}
