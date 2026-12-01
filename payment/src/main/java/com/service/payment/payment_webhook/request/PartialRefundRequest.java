package com.service.payment.payment_webhook.request;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PartialRefundRequest {
    private Long orderId;
    private Long invoiceId;
    private BigDecimal amount;
    private String reason;
}
