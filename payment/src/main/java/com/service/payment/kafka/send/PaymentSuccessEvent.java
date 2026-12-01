package com.service.payment.kafka.send;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class PaymentSuccessEvent {
    private List<Long> orderIds;
    private Long tableId;
    private String customerPhone;
    private String customerName;
    private BigDecimal totalPrice;
    private int totalOrderItem;
    private String invoiceId;
}
