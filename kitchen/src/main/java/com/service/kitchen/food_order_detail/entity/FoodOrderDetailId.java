package com.service.kitchen.food_order_detail.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data @NoArgsConstructor @AllArgsConstructor
public class FoodOrderDetailId {
    @Column(name = "food_order_id")
    private Long foodOrderId;

    @Column(name = "food_id")
    private Long foodId;
}
