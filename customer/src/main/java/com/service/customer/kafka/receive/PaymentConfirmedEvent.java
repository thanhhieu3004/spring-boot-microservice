package com.service.customer.kafka.receive;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload của topic payment.success. Hỗ trợ cả tên trường cũ (phone/fullName)
 * và tên mới (customerPhone/customerName) do Payment Service phát.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentConfirmedEvent {
    private int totalOrderItem;
    private BigDecimal totalPrice;
    private List<Long> orderIds;
    private Long invoiceId;
    private Long tableId;

    @JsonAlias({ "customerPhone" })
    private String phone;

    @JsonAlias({ "customerName" })
    private String fullName;
}
