package com.service.payment.kafka.send;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class PaymentRefundedEvent {
    private Long invoiceId;
    private Long orderId;
    private BigDecimal amount;
    private boolean fullRefund;
    private String reason;
}
