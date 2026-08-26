package com.service.order.order_detail.response.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class OrderDetailDto {
    private String foodName;
    private int quantity;
    private BigDecimal currentPrice;
    private String status;
}
