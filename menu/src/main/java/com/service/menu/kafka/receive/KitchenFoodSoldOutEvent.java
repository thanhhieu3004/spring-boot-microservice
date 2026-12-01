package com.service.menu.kafka.receive;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Event bếp báo hết món (topic kitchen.food.sold_out). */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class KitchenFoodSoldOutEvent {
    private Long foodId;
    private String foodName;
    private Long orderId;
    private Long foodOrderId;
    private int quantity;
    private BigDecimal price;
    private String reason;
}
