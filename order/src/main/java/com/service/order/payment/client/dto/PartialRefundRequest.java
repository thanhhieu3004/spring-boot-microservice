package com.service.order.payment.client.dto;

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
    private BigDecimal amount;
    private String reason;
}
