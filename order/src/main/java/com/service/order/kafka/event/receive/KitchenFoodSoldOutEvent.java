package com.service.order.kafka.event.receive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private java.math.BigDecimal price;
    private String reason;
}
