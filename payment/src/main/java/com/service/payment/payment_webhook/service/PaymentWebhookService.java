package com.service.payment.payment_webhook.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.service.payment.invoice.entity.InvoiceEntity;
import com.service.payment.invoice.service.InvoiceService;
import com.service.payment.invoice_detail.repository.InvoiceDetailRepository;
import com.service.payment.kafka.send.PaymentRefundedEvent;
import com.service.payment.kafka.service.ProducerService;
import com.service.payment.momo.dto.MoMoIpnRequest;
import com.service.payment.momo.dto.MoMoRefundResponse;
import com.service.payment.momo.service.MoMoService;
import com.service.payment.payment_webhook.entity.PaymentWebhookEntity;
import com.service.payment.payment_webhook.repository.PaymentWebhookRepository;
import com.service.payment.transaction.entity.TransactionEntity;
import com.service.payment.transaction.entity.TransactionStatus;
import com.service.payment.transaction.service.TransactionService;
import com.service.payment.vnpay.dto.RefundResponse;
import com.service.payment.vnpay.service.VNPayService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Xử lý callback thanh toán (IPN) và hoàn tiền cho VNPAY/MoMo.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookService {
    private final InvoiceService invoiceService;
    private final TransactionService transactionService;
    private final VNPayService vnpayService;
    private final MoMoService moMoService;
    private final ProducerService producerService;
    private final PaymentWebhookRepository webhookRepository;
    private final InvoiceDetailRepository invoiceDetailRepository;

    // ---------------------------------------------------------------------
    // VNPAY IPN
    // ---------------------------------------------------------------------

    @Transactional
    public Map<String, String> handleVNPayIpn(Map<String, String> params) {
        String referenceCode = params.get("vnp_TxnRef");
        boolean signatureValid = vnpayService.verifySignature(params);
        saveWebhook("VNPAY", params.toString(), referenceCode, signatureValid, false);

        if (!signatureValid) {
            return vnpayResponse("97", "Invalid signature");
        }

        TransactionEntity transaction = transactionService.findByReferenceCode(referenceCode);
        if (transaction == null) {
            return vnpayResponse("01", "Order not found");
        }
        if (transaction.getStatus() == TransactionStatus.PAID) {
            return vnpayResponse("02", "Order already confirmed");
        }

        long paidAmount = parseLong(params.get("vnp_Amount"));
        long expectedAmount = transaction.getTotalPrice().multiply(BigDecimal.valueOf(100)).longValue();
        if (paidAmount != expectedAmount) {
            return vnpayResponse("04", "Invalid amount");
        }

        transaction.setProvider("VNPAY");
        transaction.setProviderTransactionId(params.get("vnp_TransactionNo"));

        if (vnpayService.isSuccess(params)) {
            transactionService.transition(transaction, TransactionStatus.PAID);
            markInvoicePaid(transaction.getInvoiceId());
            invoiceService.sendEventSuccessPayment(transaction.getInvoiceId());
            log.info("VNPAY IPN confirmed transaction {}", referenceCode);
        } else {
            transactionService.transition(transaction, TransactionStatus.FAILED);
            log.warn("VNPAY IPN failed transaction {} code {}", referenceCode,
                    params.get("vnp_ResponseCode"));
        }
        return vnpayResponse("00", "Confirm Success");
    }

    // ---------------------------------------------------------------------
    // MoMo IPN
    // ---------------------------------------------------------------------

    @Transactional
    public Map<String, Object> handleMoMoIpn(MoMoIpnRequest request) {
        boolean signatureValid = moMoService.verifySignature(request);
        saveWebhook("MOMO", String.valueOf(request), request.getOrderId(), signatureValid, false);

        if (!signatureValid) {
            return Map.of("resultCode", 400, "message", "Invalid signature");
        }

        TransactionEntity transaction = transactionService.findByReferenceCode(request.getOrderId());
        if (transaction == null) {
            return Map.of("resultCode", 404, "message", "Order not found");
        }
        if (transaction.getStatus() == TransactionStatus.PAID) {
            return Map.of("resultCode", 0, "message", "Order already confirmed");
        }

        BigDecimal amount = new BigDecimal(request.getAmount() == null ? "0" : request.getAmount());
        if (amount.compareTo(transaction.getTotalPrice()) != 0) {
            return Map.of("resultCode", 400, "message", "Invalid amount");
        }

        transaction.setProvider("MOMO");
        transaction.setProviderTransactionId(request.getTransId());

        if (request.getResultCode() == 0) {
            transactionService.transition(transaction, TransactionStatus.PAID);
            markInvoicePaid(transaction.getInvoiceId());
            invoiceService.sendEventSuccessPayment(transaction.getInvoiceId());
            log.info("MoMo IPN confirmed transaction {}", request.getOrderId());
        } else {
            transactionService.transition(transaction, TransactionStatus.FAILED);
            log.warn("MoMo IPN failed transaction {} code {}", request.getOrderId(),
                    request.getResultCode());
        }
        return Map.of("resultCode", 0, "message", "Success");
    }

    // ---------------------------------------------------------------------
    // Refund
    // ---------------------------------------------------------------------

    @Transactional
    public RefundResponse refundFull(Long invoiceId, String reason, String ipAddr) {
        InvoiceEntity invoice = invoiceService.findById(invoiceId);
        if (invoice == null) {
            throw new RuntimeException("Hóa đơn không tồn tại: " + invoiceId);
        }
        if (!"PAID".equals(invoice.getStatus())) {
            throw new RuntimeException("Chỉ hoàn tiền được hóa đơn đã thanh toán");
        }

        TransactionEntity transaction = transactionService
                .findFirstPaidByInvoiceId(invoiceId);
        if (transaction == null) {
            throw new RuntimeException("Không tìm thấy giao dịch đã thanh toán của hóa đơn " + invoiceId);
        }

        RefundResponse result = executeProviderRefund(transaction, invoice.getTotalPrice(), reason, ipAddr);
        if (result.isSuccess()) {
            transaction.setRefundedAmount(invoice.getTotalPrice());
            transaction.setRefundReason(reason);
            transaction.setRefundedAt(Instant.now());
            transaction.setStatus(TransactionStatus.REFUNDED);
            transactionService.save(transaction);

            invoice.setStatus("REFUNDED");
            invoiceService.update(invoice);

            producerService.sendRefunded(PaymentRefundedEvent.builder()
                    .invoiceId(invoiceId)
                    .amount(invoice.getTotalPrice())
                    .fullRefund(true)
                    .reason(reason)
                    .build());
        } else {
            transaction.setStatus(TransactionStatus.REFUND_FAILED);
            transaction.setRefundReason(reason);
            transactionService.save(transaction);
        }
        return result;
    }

    @Transactional
    public RefundResponse refundPartial(Long invoiceId, Long orderId, BigDecimal amount, String reason,
            String ipAddr) {
        if (invoiceId == null && orderId == null) {
            throw new RuntimeException("Cần cung cấp invoiceId hoặc orderId để hoàn tiền");
        }

        final Long resolvedInvoiceId = invoiceId != null ? invoiceId : resolveInvoiceId(orderId);
        InvoiceEntity invoice = invoiceService.findById(resolvedInvoiceId);
        if (invoice == null) {
            throw new RuntimeException("Hóa đơn không tồn tại: " + resolvedInvoiceId);
        }
        if (!"PAID".equals(invoice.getStatus())) {
            throw new RuntimeException("Chỉ hoàn tiền được hóa đơn đã thanh toán");
        }

        TransactionEntity transaction = transactionService.findFirstPaidByInvoiceId(resolvedInvoiceId);
        if (transaction == null) {
            throw new RuntimeException("Không tìm thấy giao dịch đã thanh toán của hóa đơn " + resolvedInvoiceId);
        }

        BigDecimal refunded = transaction.getRefundedAmount() == null ? BigDecimal.ZERO
                : transaction.getRefundedAmount();
        BigDecimal remaining = transaction.getTotalPrice().subtract(refunded);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền hoàn không hợp lệ");
        }
        if (amount.compareTo(remaining) > 0) {
            throw new RuntimeException("Số tiền hoàn vượt quá số tiền còn lại (" + remaining + ")");
        }

        RefundResponse result = executeProviderRefund(transaction, amount, reason, ipAddr);
        if (result.isSuccess()) {
            BigDecimal newRefunded = refunded.add(amount);
            transaction.setRefundedAmount(newRefunded);
            transaction.setRefundReason(reason);
            transaction.setRefundedAt(Instant.now());
            if (newRefunded.compareTo(transaction.getTotalPrice()) >= 0) {
                transaction.setStatus(TransactionStatus.REFUNDED);
                invoice.setStatus("REFUNDED");
                invoiceService.update(invoice);
            }
            transactionService.save(transaction);

            producerService.sendRefunded(PaymentRefundedEvent.builder()
                    .invoiceId(resolvedInvoiceId)
                    .orderId(orderId)
                    .amount(amount)
                    .fullRefund(false)
                    .reason(reason)
                    .build());
        }
        return result;
    }

    private Long resolveInvoiceId(Long orderId) {
        var detail = invoiceDetailRepository.findFirstByIdOrderId(orderId);
        if (detail == null) {
            throw new RuntimeException("Không tìm thấy hóa đơn cho đơn hàng " + orderId);
        }
        return detail.getId().getInvoiceId();
    }

    private RefundResponse executeProviderRefund(TransactionEntity transaction, BigDecimal amount, String reason,
            String ipAddr) {
        String provider = transaction.getProvider() == null ? "CASH" : transaction.getProvider();
        return switch (provider) {
            case "VNPAY" -> vnpayService.refundPartial(transaction, amount, reason, ipAddr);
            case "MOMO" -> {
                MoMoRefundResponse response = moMoService.refund(transaction, amount, reason);
                yield RefundResponse.builder()
                        .success(response != null && response.getResultCode() == 0)
                        .message(response == null ? "Không nhận được phản hồi MoMo" : response.getMessage())
                        .providerTransactionId(response == null ? null : response.getTransId())
                        .build();
            }
            default -> RefundResponse.builder()
                    .success(true)
                    .message("Ghi nhận hoàn tiền thủ công cho phương thức " + provider)
                    .build();
        };
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private void markInvoicePaid(Long invoiceId) {
        InvoiceEntity invoice = invoiceService.findById(invoiceId);
        if (invoice != null) {
            invoice.setStatus("PAID");
            invoiceService.update(invoice);
        }
    }

    private void saveWebhook(String provider, String payload, String referenceCode, boolean valid,
            boolean processed) {
        try {
            webhookRepository.save(PaymentWebhookEntity.builder()
                    .provider(provider)
                    .payload(payload)
                    .referenceCode(referenceCode)
                    .signatureValid(valid)
                    .processed(processed)
                    .build());
        } catch (Exception e) {
            log.warn("Không thể lưu log webhook {}: {}", provider, e.getMessage());
        }
    }

    private static Map<String, String> vnpayResponse(String code, String message) {
        Map<String, String> response = new HashMap<>();
        response.put("RspCode", code);
        response.put("Message", message);
        return response;
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (Exception e) {
            return -1L;
        }
    }
}
