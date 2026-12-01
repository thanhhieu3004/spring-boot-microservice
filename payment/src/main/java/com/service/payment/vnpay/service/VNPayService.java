package com.service.payment.vnpay.service;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.service.payment.transaction.entity.TransactionEntity;
import com.service.payment.vnpay.config.VNPayConfig;
import com.service.payment.vnpay.dto.RefundResponse;
import com.service.payment.vnpay.dto.VNPayResult;

import lombok.extern.slf4j.Slf4j;

/**
 * Tích hợp VNPAY Sandbox: tạo URL thanh toán, xác thực chữ ký IPN, hoàn tiền.
 */
@Service
@Slf4j
public class VNPayService {
    private static final String VERSION = "2.1.0";
    private static final String COMMAND_PAY = "pay";
    private static final String COMMAND_REFUND = "refund";
    private static final String ORDER_TYPE = "other";
    private static final String CURRENCY = "VND";
    private static final String LOCALE = "vn";

    private final VNPayConfig config;
    private final RestClient restClient;

    public VNPayService(VNPayConfig config) {
        this.config = config;
        this.restClient = RestClient.builder().baseUrl(config.getRefundUrl()).build();
    }

    /** Tạo URL redirect sang cổng thanh toán VNPAY. */
    public String createPaymentUrl(TransactionEntity transaction, String orderInfo, String ipAddr) {
        long amount = transaction.getTotalPrice().multiply(BigDecimal.valueOf(100)).longValue();
        String createDate = now("yyyyMMddHHmmss");

        Calendar expire = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        expire.add(Calendar.MINUTE, 15);
        String expireDate = new SimpleDateFormat("yyyyMMddHHmmss").format(expire.getTime());

        Map<String, String> params = new HashMap<>();
        params.put("vnp_Version", VERSION);
        params.put("vnp_Command", COMMAND_PAY);
        params.put("vnp_TmnCode", config.getTmnCode());
        params.put("vnp_Locale", LOCALE);
        params.put("vnp_CurrCode", CURRENCY);
        params.put("vnp_TxnRef", transaction.getReferenceCode());
        params.put("vnp_OrderInfo", orderInfo);
        params.put("vnp_OrderType", ORDER_TYPE);
        params.put("vnp_Amount", String.valueOf(amount));
        params.put("vnp_ReturnUrl", config.getReturnUrl());
        params.put("vnp_IpAddr", ipAddr == null || ipAddr.isBlank() ? "127.0.0.1" : ipAddr);
        params.put("vnp_CreateDate", createDate);
        params.put("vnp_ExpireDate", expireDate);

        List<String> fieldNames = new ArrayList<>(params.keySet());
        Collections.sort(fieldNames);

        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        for (int i = 0; i < fieldNames.size(); i++) {
            String fieldName = fieldNames.get(i);
            String fieldValue = params.get(fieldName);
            if (fieldValue == null || fieldValue.isEmpty()) {
                continue;
            }
            hashData.append(fieldName).append('=').append(encode(fieldValue));
            query.append(encode(fieldName)).append('=').append(encode(fieldValue));
            if (i < fieldNames.size() - 1) {
                hashData.append('&');
                query.append('&');
            }
        }

        String secureHash = hmacSha512(config.getHashSecret(), hashData.toString());
        query.append("&vnp_SecureHash=").append(secureHash);
        return config.getPaymentUrl() + "?" + query;
    }

    /** Xác thực chữ ký của IPN/Return. */
    public boolean verifySignature(Map<String, String> params) {
        String receivedHash = params.get("vnp_SecureHash");
        if (receivedHash == null || receivedHash.isBlank()) {
            return false;
        }

        Map<String, String> signed = new HashMap<>(params);
        signed.remove("vnp_SecureHash");
        signed.remove("vnp_SecureHashType");

        List<String> fieldNames = new ArrayList<>(signed.keySet());
        Collections.sort(fieldNames);

        StringBuilder hashData = new StringBuilder();
        for (int i = 0; i < fieldNames.size(); i++) {
            String fieldName = fieldNames.get(i);
            String fieldValue = signed.get(fieldName);
            if (fieldValue == null || fieldValue.isEmpty()) {
                continue;
            }
            hashData.append(fieldName).append('=').append(encode(fieldValue));
            if (i < fieldNames.size() - 1) {
                hashData.append('&');
            }
        }

        String expected = hmacSha512(config.getHashSecret(), hashData.toString());
        return expected.equalsIgnoreCase(receivedHash);
    }

    public boolean isSuccess(Map<String, String> params) {
        return "00".equals(params.get("vnp_ResponseCode"))
                && "00".equals(params.get("vnp_TransactionStatus"));
    }

    /**
     * Hoàn tiền toàn phần qua VNPAY.
     *
     * @param transaction giao dịch gốc (đã PAID)
     * @param reason      lý do hoàn tiền
     */
    public RefundResponse refund(TransactionEntity transaction, String reason, String ipAddr) {
        return refund(transaction, transaction.getTotalPrice(), reason, ipAddr, "02");
    }

    /** Hoàn tiền một phần qua VNPAY (transactionType = 03). */
    public RefundResponse refundPartial(TransactionEntity transaction, BigDecimal amount, String reason,
            String ipAddr) {
        return refund(transaction, amount, reason, ipAddr, "03");
    }

    private RefundResponse refund(TransactionEntity transaction, BigDecimal refundAmount, String reason,
            String ipAddr, String transactionType) {
        try {
            String requestId = transaction.getReferenceCode() + "-RF";
            String amount = refundAmount.multiply(BigDecimal.valueOf(100)).longValue() + "";
            String createDate = now("yyyyMMddHHmmss");
            String orderInfo = "Hoan tien don hang " + transaction.getReferenceCode();

            Map<String, String> params = new HashMap<>();
            params.put("vnp_RequestId", requestId);
            params.put("vnp_Version", VERSION);
            params.put("vnp_Command", COMMAND_REFUND);
            params.put("vnp_TmnCode", config.getTmnCode());
            params.put("vnp_TransactionType", transactionType);
            params.put("vnp_TxnRef", transaction.getReferenceCode());
            params.put("vnp_Amount", amount);
            params.put("vnp_OrderInfo", orderInfo);
            params.put("vnp_TransactionNo", transaction.getProviderTransactionId() == null ? ""
                    : transaction.getProviderTransactionId());
            params.put("vnp_TransactionDate", now("yyyyMMddHHmmss"));
            params.put("vnp_CreateBy", "system");
            params.put("vnp_CreateDate", createDate);
            params.put("vnp_IpAddr", ipAddr == null || ipAddr.isBlank() ? "127.0.0.1" : ipAddr);

            String hashData = params.get("vnp_RequestId") + "|" + params.get("vnp_Version") + "|"
                    + params.get("vnp_Command") + "|" + params.get("vnp_TmnCode") + "|"
                    + params.get("vnp_TransactionType") + "|" + params.get("vnp_TxnRef") + "|"
                    + params.get("vnp_Amount") + "|" + params.get("vnp_TransactionNo") + "|"
                    + params.get("vnp_TransactionDate") + "|" + params.get("vnp_CreateBy") + "|"
                    + params.get("vnp_CreateDate") + "|" + params.get("vnp_IpAddr") + "|"
                    + params.get("vnp_OrderInfo");
            params.put("vnp_SecureHash", hmacSha512(config.getHashSecret(), hashData));

            VNPayResult result = restClient.post()
                    .body(params)
                    .retrieve()
                    .body(VNPayResult.class);

            if (result != null && "00".equals(result.getVnpResponseCode())) {
                return RefundResponse.builder().success(true)
                        .message("Hoàn tiền VNPAY thành công")
                        .providerTransactionId(result.getVnpTransactionNo()).build();
            }
            return RefundResponse.builder().success(false)
                    .message(result == null ? "Không nhận được phản hồi VNPAY"
                            : "VNPAY refund failed: " + result.getVnpResponseCode() + " - "
                                    + result.getVnpMessage())
                    .build();
        } catch (Exception e) {
            log.error("VNPAY refund failed for {}", transaction.getReferenceCode(), e);
            return RefundResponse.builder().success(false)
                    .message("Lỗi gọi VNPAY refund: " + e.getMessage()).build();
        }
    }

    public static String hmacSha512(String key, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            hmac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] bytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Không thể tạo chữ ký HmacSHA512", e);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.US_ASCII).replace("+", "%20");
    }

    private static String now(String pattern) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        formatter.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        return formatter.format(Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).getTime());
    }
}
