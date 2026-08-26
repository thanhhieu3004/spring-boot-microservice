package com.service.order.order.request;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data @Builder
public class OrderUpdateRequest {
    private String customerPhone;
    private String customerName;
    private BigDecimal totalPrice;
    List<Food> foods;
    private Long restaurantId;
    private Long floorId;
    private Long tableId;
    private Long id;
    private String status;
}
