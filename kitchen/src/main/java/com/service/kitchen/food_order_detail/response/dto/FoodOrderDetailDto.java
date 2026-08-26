package com.service.kitchen.food_order_detail.response.dto;

import com.service.kitchen.food_order_detail.entity.DetailStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data
public class FoodOrderDetailDto {
    private String foodName;
    private Long foodId;
    private Long foodOrderId;
    private int quantity;
    private DetailStatus status;
}
