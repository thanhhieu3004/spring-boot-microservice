package com.service.payment.momo.service;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.service.payment.momo.config.MoMoConfig;
import com.service.payment.momo.dto.MoMoIpnRequest;
import com.service.payment.momo.dto.MoMoPaymentResponse;
import com.service.payment.momo.dto.MoMoRefundResponse;
import com.service.payment.transaction.entity.TransactionEntity;

import lombok.extern.slf4j.Slf4j;

/**
 * Tích hợp MoMo Sandbox (requestType = captureWallet).
 */
@Service
@Slf4j
public class MoMoService {
    private final MoMoConfig config;
    private final RestClient restClient;

    public MoMoService(MoMoConfig config) {
        this.config = config;
        this.restClient = RestClient.builder().baseUrl(config.getEndpoint()).build();
    }

    /** Tạo yêu cầu thanh toán MoMo, trả về payUrl/deeplink/qrCodeUrl. */
    public MoMoPaymentResponse createPayment(TransactionEntity transaction, String orderInfo) {
        String requestId = transaction.getReferenceCode() + "-" + UUID.randomUUID().toString().substring(0, 8);
        String orderId = transaction.getReferenceCode();
        String amount = String.valueOf(transaction.getTotalPrice().longValue());
        String extraData = "";

        String rawHash = "accessKey=" + config.getAccessKey()
                + "&amount=" + amount
                + "&extraData=" + extraData
                + "&ipnUrl=" + config.getIpnUrl()
                + "&orderId=" + orderId
                + "&orderInfo=" + orderInfo
                + "&partnerCode=" + config.getPartnerCode()
                + "&redirectUrl=" + config.getRedirectUrl()
                + "&requestId=" + requestId
                + "&requestType=" + config.getRequestType();

        Map<String, Object> body = new HashMap<>();
        body.put("partnerCode", config.getPartnerCode());
        body.put("partnerName", "Restaurant Payment");
        body.put("storeId", "RestaurantStore");
        body.put("requestId", requestId);
        body.put("amount", transaction.getTotalPrice().longValue());
        body.put("orderId", orderId);
        body.put("orderInfo", orderInfo);
        body.put("redirectUrl", config.getRedirectUrl());
        body.put("ipnUrl", config.getIpnUrl());
        body.put("lang", "vi");
        body.put("requestType", config.getRequestType());
        body.put("autoCapture", true);
        body.put("extraData", extraData);
        body.put("signature", hmacSha256(config.getSecretKey(), rawHash));

        try {
            MoMoPaymentResponse response = restClient.post()
                    .uri("/create")
                    .body(body)
                    .retrieve()
                    .body(MoMoPaymentResponse.class);
            if (response == null) {
                throw new IllegalStateException("MoMo không trả về dữ liệu");
            }
            return response;
        } catch (Exception e) {
            log.error("MoMo create payment failed for {}", orderId, e);
            throw new RuntimeException("Không thể tạo thanh toán MoMo: " + e.getMessage(), e);
        }
    }

    /** Xác thực chữ ký IPN của MoMo. */
    public boolean verifySignature(MoMoIpnRequest request) {
        String rawHash = "accessKey=" + config.getAccessKey()
                + "&amount=" + nullSafe(request.getAmount())
                + "&extraData=" + nullSafe(request.getExtraData())
                + "&message=" + nullSafe(request.getMessage())
                + "&orderId=" + nullSafe(request.getOrderId())
                + "&orderInfo=" + nullSafe(request.getOrderInfo())
                + "&orderType=" + nullSafe(request.getOrderType())
                + "&partnerCode=" + nullSafe(request.getPartnerCode())
                + "&payType=" + nullSafe(request.getPayType())
                + "&requestId=" + nullSafe(request.getRequestId())
                + "&responseTime=" + (request.getResponseTime() == null ? "" : request.getResponseTime())
                + "&resultCode=" + request.getResultCode()
                + "&transId=" + nullSafe(request.getTransId());
        String expected = hmacSha256(config.getSecretKey(), rawHash);
        return expected.equalsIgnoreCase(request.getSignature());
    }

    /** Hoàn tiền toàn phần MoMo. */
    public MoMoRefundResponse refund(TransactionEntity transaction, String reason) {
        return refund(transaction, transaction.getTotalPrice(), reason);
    }

    /** Hoàn tiền một phần MoMo. */
    public MoMoRefundResponse refund(TransactionEntity transaction, java.math.BigDecimal refundAmount,
            String reason) {
        String requestId = transaction.getReferenceCode() + "-RF-" + UUID.randomUUID().toString().substring(0, 8);
        String amount = String.valueOf(refundAmount.longValue());
        String description = reason == null ? "Hoan tien don hang" : reason;

        String rawHash = "accessKey=" + config.getAccessKey()
                + "&amount=" + amount
                + "&description=" + description
                + "&orderId=" + transaction.getReferenceCode()
                + "&partnerCode=" + config.getPartnerCode()
                + "&requestId=" + requestId
                + "&transId=" + (transaction.getProviderTransactionId() == null ? ""
                        : transaction.getProviderTransactionId());

        Map<String, Object> body = new HashMap<>();
        body.put("partnerCode", config.getPartnerCode());
        body.put("orderId", transaction.getReferenceCode());
        body.put("requestId", requestId);
        body.put("amount", refundAmount.longValue());
        body.put("transId", transaction.getProviderTransactionId());
        body.put("lang", "vi");
        body.put("description", description);
        body.put("signature", hmacSha256(config.getSecretKey(), rawHash));

        try {
            return RestClient.create(config.getRefundEndpoint())
                    .post()
                    .body(body)
                    .retrieve()
                    .body(MoMoRefundResponse.class);
        } catch (Exception e) {
            log.error("MoMo refund failed for {}", transaction.getReferenceCode(), e);
            MoMoRefundResponse response = new MoMoRefundResponse();
            response.setResultCode(-1);
            response.setMessage("Lỗi gọi MoMo refund: " + e.getMessage());
            return response;
        }
    }

    public static String hmacSha256(String key, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA256");
            hmac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] bytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Không thể tạo chữ ký HmacSHA256", e);
        }
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
