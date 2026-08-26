package com.service.order.order.request;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCreateRequest {
    private String customerPhone;
    private String customerName;
    private BigDecimal totalPrice;
    List<Food> foods;
    private Long restaurantId;
    private Long floorId;
    private Long tableId;
}
