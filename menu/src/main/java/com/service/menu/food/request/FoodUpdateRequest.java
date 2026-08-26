package com.service.menu.food.request;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class FoodUpdateRequest {
    private String url;
    private BigDecimal price;
    private Long categoryId;
}
