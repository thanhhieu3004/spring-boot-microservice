package com.service.customer.customer.client.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class OrderDetailDto {
    private String foodName;
    private Long foodId;
    private int quantity;
    private BigDecimal price;
}
