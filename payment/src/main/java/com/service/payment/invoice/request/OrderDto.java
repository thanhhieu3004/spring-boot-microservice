package com.service.payment.invoice.request;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data @Builder
public class OrderDto {
    private Long id;

    private String customerPhone;

    private String customerName;

    private Long tableId;

    private Long floorId;

    private Long restaurantId;

    private BigDecimal totalPrice;
}
